/*    */ package org.example;
/*    */ import java.util.Set;
/*    */ import net.kyori.adventure.text.Component;
/*    */ import net.kyori.adventure.text.TextComponent;
/*    */ import net.kyori.adventure.text.format.NamedTextColor;
/*    */ import net.kyori.adventure.text.format.TextColor;
/*    */ import net.kyori.adventure.text.format.TextDecoration;
/*    */ import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
/*    */ import org.bukkit.Bukkit;
/*    */ import org.bukkit.Material;
/*    */ import org.bukkit.entity.Player;
/*    */ import org.bukkit.event.EventHandler;
/*    */ import org.bukkit.event.EventPriority;
/*    */ import org.bukkit.event.inventory.InventoryOpenEvent;
/*    */ import org.bukkit.inventory.Inventory;
/*    */ import org.bukkit.inventory.ItemStack;
/*    */ import org.bukkit.inventory.meta.ItemMeta;
/*    */ import org.bukkit.plugin.Plugin;
/*    */ 
/*    */ final class FirearmNameStyleListener implements Listener {
/* 21 */   private static final Set<Integer> FIREARM_MODEL_IDS = Set.of(Integer.valueOf(2), Integer.valueOf(4), Integer.valueOf(5), Integer.valueOf(6), Integer.valueOf(8), Integer.valueOf(9), Integer.valueOf(17), Integer.valueOf(18), Integer.valueOf(24), Integer.valueOf(25));
/*    */   
/*    */   FirearmNameStyleListener(Plugin plugin) {
/* 24 */     Bukkit.getScheduler().runTaskTimer(plugin, this::updateOnlineItems, 1L, 10L);
/*    */   }
/*    */   
/*    */   @EventHandler(priority = EventPriority.MONITOR)
/*    */   public void onInventoryOpen(InventoryOpenEvent event) {
/* 29 */     updateInventory(event.getView().getTopInventory());
/* 30 */     updateInventory((Inventory)event.getPlayer().getInventory());
/*    */   }
/*    */   
/*    */   private void updateOnlineItems() {
/* 34 */     for (Player player : Bukkit.getOnlinePlayers()) {
/* 35 */       updateInventory((Inventory)player.getInventory());
/* 36 */       updateInventory(player.getOpenInventory().getTopInventory());
/*    */     } 
/*    */   }
/*    */   
/*    */   private void updateInventory(Inventory inventory) {
/* 41 */     for (ItemStack item : inventory.getContents()) {
/* 42 */       updateItemName(item);
/*    */     }
/*    */   }
/*    */   
/*    */   private void updateItemName(ItemStack item) {
/* 47 */     if (item == null || !item.hasItemMeta()) {
/*    */       return;
/*    */     }
/* 50 */     ItemMeta meta = item.getItemMeta();
/* 51 */     if (!isFirearm(item, meta) && !AdditionalItemFactory.isMagazine(item)) {
/*    */       return;
/*    */     }
/*    */ 
/*    */     
/* 56 */     String name = (meta.displayName() == null) ? "" : PlainTextComponentSerializer.plainText().serialize(meta.displayName());
/*    */ 
/*    */     
/* 59 */     Component normalized = ((TextComponent)Component.text(name, (TextColor)NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false)).decoration(TextDecoration.BOLD, false);
/* 60 */     if (!normalized.equals(meta.displayName())) {
/* 61 */       meta.displayName(normalized);
/* 62 */       item.setItemMeta(meta);
/*    */     } 
/*    */   }
/*    */   
/*    */   private boolean isFirearm(ItemStack item, ItemMeta meta) {
/* 67 */     return (item.getType() == Material.CROSSBOW && meta.hasCustomModelData() && FIREARM_MODEL_IDS
/* 68 */       .contains(Integer.valueOf(meta.getCustomModelData())));
/*    */   }
/*    */ }


/* Location:              C:\Users\signo\Downloads\0-ArmiAtl.jar!\org\example\FirearmNameStyleListener.class
 * Java compiler version: 21 (65.0)
 * JD-Core Version:       1.1.3
 */