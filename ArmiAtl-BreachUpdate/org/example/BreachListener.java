package org.example;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Openable;
import org.bukkit.block.data.type.Door;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BreachListener implements Listener {

    private final JavaPlugin plugin;
    private final AdditionalItemFactory items;
    private final Map<UUID, BukkitTask> activeBreaches = new HashMap<>();

    public BreachListener(JavaPlugin plugin, AdditionalItemFactory items) {
        this.plugin = plugin;
        this.items = items;
    }

    // --- 1. ASCIA VIGILI DEL FUOCO (Tasto sinistro come rottura blocco normale) ---
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAxeStartBreak(BlockDamageEvent event) {
        Player player = event.getPlayer();
        ItemStack held = player.getInventory().getItemInMainHand();
        if (!items.isType(held, "ascia_vdf")) return;

        Block block = event.getBlock();
        if (!isWoodenBreakable(block.getType())) {
            event.setCancelled(true);
            return;
        }

        event.setInstaBreak(false);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAxeFinishBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        ItemStack held = player.getInventory().getItemInMainHand();
        if (!items.isType(held, "ascia_vdf")) return;

        Block block = getTargetBlock(event.getBlock());
        event.setCancelled(true);

        if (!isWoodenBreakable(block.getType())) return;

        String tipo = getBlockCategory(block.getType());
        if (tipo.equals("porta")) {
            player.performCommand("azione Una porta e stata sfondata");
        } else if (tipo.equals("cancelletto")) {
            player.performCommand("azione Un cancelletto e stato sfondato");
        } else if (tipo.equals("botola")) {
            player.performCommand("azione Una botola e stata sfondata");
        }

        breachAndAutoClose(block);
    }

    // --- 2. PIEDE DI PORCO & ARIETE (Tasto destro + attesa 6 secondi + barra) ---
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onRightClickBreach(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Block clicked = event.getClickedBlock();
        if (clicked == null) return;

        Player player = event.getPlayer();
        ItemStack held = player.getInventory().getItemInMainHand();

        boolean isCrowbar = items.isType(held, "piede_di_porco");
        boolean isRam = items.isType(held, "ariete");
        if (!isCrowbar && !isRam) return;

        Block block = getTargetBlock(clicked);
        Material mat = block.getType();

        if (isCrowbar && !isCrowbarTarget(mat)) return;
        if (isRam && !isRamTarget(mat)) return;

        event.setCancelled(true);

        if (activeBreaches.containsKey(player.getUniqueId())) return;
        if (block.getBlockData() instanceof Openable openable && openable.isOpen()) return;

        String tipo = getBlockCategory(mat);
        if (tipo.equals("porta")) {
            player.performCommand("azione Una porta sta venendo sfondata");
        } else if (tipo.equals("cancelletto")) {
            player.performCommand("azione Un cancelletto sta venendo sfondato");
        } else if (tipo.equals("botola")) {
            player.performCommand("azione Una botola sta venendo sfondata");
        }

        int heldSlot = player.getInventory().getHeldItemSlot();
        String expectedType = isCrowbar ? "piede_di_porco" : "ariete";

        BukkitTask task = new BukkitRunnable() {
            int elapsedTicks = 0;
            final int totalTicks = 120; // 6 secondi
            final int barLength = 20;   // Stessa grandezza originale

            @Override
            public void run() {
                if (!player.isOnline() || player.isDead()
                        || player.getInventory().getHeldItemSlot() != heldSlot
                        || !items.isType(player.getInventory().getItemInMainHand(), expectedType)
                        || !player.getWorld().equals(block.getWorld())
                        || player.getLocation().distanceSquared(block.getLocation().add(0.5, 0.5, 0.5)) > 25.0) {
                    cancelBreach(player.getUniqueId());
                    player.sendActionBar(AtlantisActionBar.notice("Sfondamento interrotto", NamedTextColor.RED));
                    return;
                }

                if (elapsedTicks % 20 == 0) {
                    block.getWorld().playSound(block.getLocation(), Sound.BLOCK_ANVIL_LAND, 0.6f, 0.8f);
                }

                int filled = Math.min(barLength, (int) Math.round(((double) elapsedTicks / totalTicks) * barLength));
                Component bar = Component.text("█".repeat(filled), NamedTextColor.GREEN)
                        .append(Component.text("█".repeat(barLength - filled), NamedTextColor.DARK_GRAY));
                player.sendActionBar(bar);

                if (elapsedTicks >= totalTicks) {
                    cancelBreach(player.getUniqueId());

                    if (tipo.equals("porta")) {
                        player.performCommand("azione Una porta e stata sfondata");
                    } else if (tipo.equals("cancelletto")) {
                        player.performCommand("azione Un cancelletto e stato sfondato");
                    } else if (tipo.equals("botola")) {
                        player.performCommand("azione Una botola e stata sfondata");
                    }

                    breachAndAutoClose(block);
                    return;
                }

                elapsedTicks += 2;
            }
        }.runTaskTimer(plugin, 0L, 2L);

        activeBreaches.put(player.getUniqueId(), task);
    }

    private void cancelBreach(UUID playerId) {
        BukkitTask task = activeBreaches.remove(playerId);
        if (task != null) task.cancel();
    }

    private void breachAndAutoClose(Block block) {
        block.getWorld().playSound(block.getLocation(), Sound.ENTITY_ZOMBIE_BREAK_WOODEN_DOOR, 1.0f, 1.0f);

        if (block.getType() == Material.IRON_BARS) {
            BlockData savedData = block.getBlockData().clone();
            block.setType(Material.AIR);
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (block.getType() == Material.AIR) {
                    block.setBlockData(savedData);
                }
            }, 6000L);
            return;
        }

        BlockData data = block.getBlockData();
        if (data instanceof Openable openable) {
            openable.setOpen(true);
            block.setBlockData(openable);

            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                Block current = block.getLocation().getBlock();
                if (current.getBlockData() instanceof Openable currentOpenable && currentOpenable.isOpen()) {
                    currentOpenable.setOpen(false);
                    current.setBlockData(currentOpenable);
                }
            }, 6000L); // 5 minuti
        }
    }

    private Block getTargetBlock(Block block) {
        if (block.getBlockData() instanceof Door door && door.getHalf() == Bisected.Half.TOP) {
            return block.getRelative(BlockFace.DOWN);
        }
        return block;
    }

    private boolean isWoodenBreakable(Material mat) {
        String name = mat.name();
        return (name.endsWith("_DOOR") && mat != Material.IRON_DOOR)
                || (name.endsWith("_TRAPDOOR") && mat != Material.IRON_TRAPDOOR)
                || name.endsWith("_FENCE_GATE");
    }

    private boolean isCrowbarTarget(Material mat) {
        return mat == Material.IRON_DOOR || mat == Material.IRON_BARS;
    }

    private boolean isRamTarget(Material mat) {
        String name = mat.name();
        return name.endsWith("_DOOR") || name.endsWith("_FENCE_GATE");
    }

    private String getBlockCategory(Material mat) {
        String name = mat.name();
        if (name.endsWith("_FENCE_GATE")) return "cancelletto";
        if (name.endsWith("_TRAPDOOR")) return "botola";
        return "porta";
    }
}
