/*    */ package org.example;
/*    */ 
/*    */ import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
/*    */ import org.bukkit.event.EventHandler;
/*    */ import org.bukkit.event.EventPriority;
/*    */ import org.bukkit.event.Listener;
/*    */ import org.bukkit.event.inventory.InventoryOpenEvent;
/*    */ import org.bukkit.inventory.Inventory;
/*    */ 
/*    */ final class ArsenalItemsListener implements Listener {
/*    */   private final AdditionalItemFactory items;
/*    */   
/*    */   ArsenalItemsListener(AdditionalItemFactory items) {
/* 14 */     this.items = items;
/*    */   }
/*    */   
/*    */   @EventHandler(priority = EventPriority.HIGHEST)
/*    */   public void addUtilityItemsToArsenals(InventoryOpenEvent event) {
/* 19 */     String title = PlainTextComponentSerializer.plainText().serialize(event.getView().title());
/* 20 */     Inventory inventory = event.getView().getTopInventory();
/* 21 */     if (title.equals("Arsenale Armi") && inventory.getSize() == 27) {
/* 22 */       inventory.setItem(17, null);
/* 23 */       for (int slot = 18; slot <= 21; slot++) {
/* 24 */         inventory.setItem(slot, null);
/*    */       }
/* 26 */     } else if (title.equals("Arsenale Munizioni") && inventory.getSize() == 27) {
/* 27 */       inventory.setItem(22, this.items.createTaserDarts());
/*    */     } 
/*    */   }
/*    */ }


/* Location:              C:\Users\signo\Downloads\0-ArmiAtl.jar!\org\example\ArsenalItemsListener.class
 * Java compiler version: 21 (65.0)
 * JD-Core Version:       1.1.3
 */