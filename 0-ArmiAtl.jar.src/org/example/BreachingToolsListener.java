package org.example;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Openable;
import org.bukkit.block.data.type.Door;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

/** Handles the axe, crowbar and ram distributed by /oggetti. */
final class BreachingToolsListener implements Listener {
    private static final int BREACH_TICKS = 20 * 6;
    private static final long RESET_TICKS = 20L * 60L * 5L;
    private static final int PROGRESS_SEGMENTS = 46;

    private final JavaPlugin plugin;
    private final NamespacedKey toolKey;
    private final Map<UUID, BukkitTask> activeBreaches = new HashMap<>();

    BreachingToolsListener(JavaPlugin plugin) {
        this.plugin = plugin;
        this.toolKey = new NamespacedKey(plugin, "breaching_tool");
    }

    static ItemStack createFireAxe(JavaPlugin plugin) {
        return createTool(plugin, Material.IRON_AXE, 1, "Ascia Vigili del Fuoco", "fire_axe");
    }

    static ItemStack createCrowbar(JavaPlugin plugin) {
        return createTool(plugin, Material.STICK, 65, "Piede di porco", "crowbar");
    }

    static ItemStack createRam(JavaPlugin plugin) {
        return createTool(plugin, Material.STICK, 66, "Ariete", "ram");
    }

    private static ItemStack createTool(JavaPlugin plugin, Material material, int model, String name, String id) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(name, NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        meta.setCustomModelData(model);
        meta.setMaxStackSize(1);
        meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "breaching_tool"), PersistentDataType.STRING, id);
        item.setItemMeta(meta);
        return item;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockDamage(BlockDamageEvent event) {
        Player player = event.getPlayer();
        if (!"fire_axe".equals(toolType(player.getInventory().getItemInMainHand())) || !isWoodenOpenable(event.getBlock())) {
            return;
        }
        event.setCancelled(true);
        beginBreach(player, event.getBlock(), 30, true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND || event.getClickedBlock() == null) {
            return;
        }
        Player player = event.getPlayer();
        String tool = toolType(event.getItem());
        Block target = event.getClickedBlock();

        if ("fire_axe".equals(tool) && event.getAction() == Action.LEFT_CLICK_BLOCK && isWoodenOpenable(target)) {
            event.setCancelled(true);
            beginBreach(player, target, 30, true);
            return;
        }
        if ((event.getAction() != Action.RIGHT_CLICK_BLOCK) || !("crowbar".equals(tool) || "ram".equals(tool))) {
            return;
        }
        if (!isAllowedTarget(tool, target)) {
            return;
        }
        event.setCancelled(true);
        beginBreach(player, target, BREACH_TICKS, false);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        BukkitTask task = activeBreaches.remove(event.getPlayer().getUniqueId());
        if (task != null) {
            task.cancel();
        }
    }

    private boolean isAllowedTarget(String tool, Block block) {
        Material material = block.getType();
        if (material == Material.IRON_BARS) {
            return "crowbar".equals(tool);
        }
        if (block.getBlockData() instanceof Door || isTrapdoor(block)) {
            if ("ram".equals(tool)) {
                return true;
            }
            return isIron(material);
        }
        return isGate(block) && "ram".equals(tool);
    }

    private boolean isWoodenOpenable(Block block) {
        Material material = block.getType();
        return !isIron(material) && (block.getBlockData() instanceof Door || isTrapdoor(block) || isGate(block));
    }

    private boolean isIron(Material material) {
        return material.name().startsWith("IRON_");
    }

    private boolean isTrapdoor(Block block) {
        return block.getBlockData() instanceof org.bukkit.block.data.type.TrapDoor;
    }

    private boolean isGate(Block block) {
        return block.getBlockData() instanceof org.bukkit.block.data.type.Gate;
    }

    private String toolType(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return null;
        }
        return item.getItemMeta().getPersistentDataContainer().get(toolKey, PersistentDataType.STRING);
    }

    private void beginBreach(Player player, Block block, int durationTicks, boolean axe) {
        UUID playerId = player.getUniqueId();
        BukkitTask previous = activeBreaches.remove(playerId);
        if (previous != null) {
            previous.cancel();
        }

        String noun = nounFor(block);
        if (!axe) {
            runAction("Una " + noun + " sta venendo sfondata");
        }
        final int[] elapsed = {0};
        BukkitTask task = new BukkitRunnable() {
            @Override
            public void run() {
                if (!player.isOnline() || !block.getWorld().isChunkLoaded(block.getChunk().getX(), block.getChunk().getZ())) {
                    activeBreaches.remove(playerId);
                    cancel();
                    return;
                }
                elapsed[0] += 2;
                showProgress(player, elapsed[0] / (double) durationTicks);
                if (elapsed[0] < durationTicks) {
                    return;
                }
                activeBreaches.remove(playerId);
                cancel();
                openTemporarily(block);
                if (axe) {
                    runAction("Una " + noun + " è stata sfondata");
                } else {
                    runAction("Una " + noun + " è stata sfondata");
                }
                player.sendActionBar(Component.empty());
            }
        }.runTaskTimer(plugin, 0L, 2L);
        activeBreaches.put(playerId, task);
    }

    private String nounFor(Block block) {
        if (isGate(block)) {
            return "cancelletto";
        }
        if (isTrapdoor(block)) {
            return "botola";
        }
        return "porta";
    }

    private void showProgress(Player player, double progress) {
        int green = (int) Math.round(PROGRESS_SEGMENTS * Math.min(1.0, progress));
        Component bar = Component.empty();
        if (green > 0) {
            bar = bar.append(Component.text("▏".repeat(green), NamedTextColor.GREEN));
        }
        if (green < PROGRESS_SEGMENTS) {
            bar = bar.append(Component.text("▏".repeat(PROGRESS_SEGMENTS - green), NamedTextColor.GRAY));
        }
        player.sendActionBar(bar.decoration(TextDecoration.ITALIC, false));
    }

    private void runAction(String message) {
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "azione " + message);
    }

    private void openTemporarily(Block block) {
        if (block.getType() == Material.IRON_BARS) {
            BlockState original = block.getState();
            block.setType(Material.AIR, false);
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (block.getType().isAir()) {
                    original.update(true, false);
                }
            }, RESET_TICKS);
            return;
        }

        BlockData data = block.getBlockData().clone();
        if (!(data instanceof Openable openable)) {
            return;
        }
        Block pairedBlock = null;
        BlockData pairedData = null;
        if (data instanceof Door door) {
            pairedBlock = block.getRelative(door.getHalf() == Door.Half.TOP ? org.bukkit.block.BlockFace.DOWN : org.bukkit.block.BlockFace.UP);
            if (pairedBlock.getType() == block.getType()) {
                pairedData = pairedBlock.getBlockData().clone();
            }
        }

        openable.setOpen(true);
        block.setBlockData(data, false);
        if (pairedBlock != null && pairedData instanceof Door pairedDoor) {
            pairedDoor.setOpen(true);
            pairedBlock.setBlockData(pairedData, false);
        }

        Block finalPairedBlock = pairedBlock;
        BlockData finalPairedData = pairedData;
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (block.getType() == data.getMaterial() && block.getBlockData() instanceof Openable current && current.isOpen()) {
                block.setBlockData(data, false);
            }
            if (finalPairedBlock != null && finalPairedData != null
                    && finalPairedBlock.getType() == finalPairedData.getMaterial()) {
                finalPairedBlock.setBlockData(finalPairedData, false);
            }
        }, RESET_TICKS);
    }
}
