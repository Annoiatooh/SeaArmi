package org.example;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

final class ObjectsMenuListener implements Listener {
    private static final String MENU_TITLE = "Oggetti";
    private final AdditionalItemFactory items;
    private final JavaPlugin plugin;

    ObjectsMenuListener(AdditionalItemFactory items) {
        this.items = items;
        this.plugin = JavaPlugin.getProvidingPlugin(ObjectsMenuListener.class);
        Bukkit.getPluginManager().registerEvents(new BreachingToolsListener(plugin), plugin);
    }

    boolean openMenu(CommandSender sender, org.bukkit.command.Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Questo comando può essere usato solo da un giocatore.");
            return true;
        }

        Inventory inventory = Bukkit.createInventory(null, 27,
                Component.text(MENU_TITLE, NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fillerMeta = filler.getItemMeta();
        fillerMeta.displayName(Component.text(" "));
        filler.setItemMeta(fillerMeta);
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            inventory.setItem(slot, filler);
        }

        inventory.setItem(0, BreachingToolsListener.createFireAxe(plugin));
        inventory.setItem(1, BreachingToolsListener.createCrowbar(plugin));
        inventory.setItem(2, BreachingToolsListener.createRam(plugin));
        inventory.setItem(10, items.createTaser());
        inventory.setItem(12, items.createNightVisionVisor());
        inventory.setItem(14, items.createHandcuffs());
        inventory.setItem(16, items.createRope());
        inventory.setItem(18, items.createTronchesi());
        inventory.setItem(22, items.createSmokeGrenade());
        player.openInventory(inventory);
        return true;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!isObjectsMenu(event)) {
            return;
        }
        event.setCancelled(true);
        HumanEntity human = event.getWhoClicked();
        int slot = event.getRawSlot();
        if (!(human instanceof Player player) || slot < 0 || slot >= event.getView().getTopInventory().getSize()) {
            return;
        }

        ItemStack item = switch (slot) {
            case 0 -> BreachingToolsListener.createFireAxe(plugin);
            case 1 -> BreachingToolsListener.createCrowbar(plugin);
            case 2 -> BreachingToolsListener.createRam(plugin);
            case 10 -> items.createTaser();
            case 12 -> items.createNightVisionVisor();
            case 14 -> items.createHandcuffs();
            case 16 -> items.createRope();
            case 18 -> items.createTronchesi();
            case 22 -> items.createSmokeGrenade();
            default -> null;
        };
        if (item != null) {
            player.getInventory().addItem(item).values()
                    .forEach(leftover -> player.getWorld().dropItemNaturally(player.getLocation(), leftover));
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (isObjectsMenu(event)) {
            event.setCancelled(true);
        }
    }

    private boolean isObjectsMenu(InventoryEvent event) {
        return MENU_TITLE.equals(PlainTextComponentSerializer.plainText().serialize(event.getView().title()));
    }
}
