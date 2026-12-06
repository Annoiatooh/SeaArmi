/*    */ package org.example;
/*    */ import net.kyori.adventure.text.Component;
/*    */ import net.kyori.adventure.text.format.NamedTextColor;
/*    */ import net.kyori.adventure.text.format.TextColor;
/*    */ import net.kyori.adventure.text.format.TextDecoration;
/*    */ import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
/*    */ import org.bukkit.Bukkit;
/*    */ import org.bukkit.Material;
/*    */ import org.bukkit.command.CommandSender;
/*    */ import org.bukkit.entity.HumanEntity;
/*    */ import org.bukkit.entity.Player;
/*    */ import org.bukkit.event.EventHandler;
/*    */ import org.bukkit.event.Listener;
/*    */ import org.bukkit.event.inventory.InventoryClickEvent;
/*    */ import org.bukkit.event.inventory.InventoryDragEvent;
/*    */ import org.bukkit.event.inventory.InventoryEvent;
/*    */ import org.bukkit.inventory.Inventory;
/*    */ import org.bukkit.inventory.ItemStack;
/*    */ import org.bukkit.inventory.meta.ItemMeta;
/*    */ 
/*    */ final class ObjectsMenuListener implements Listener {
/*    */   private static final String MENU_TITLE = "Oggetti";
/*    */   private final AdditionalItemFactory items;
/*    */   
/*    */   ObjectsMenuListener(AdditionalItemFactory items) {
/* 26 */     this.items = items;
/*    */   }
/*    */   boolean openMenu(CommandSender sender, Command command, String label, String[] args) {
/*    */     Player player;
/* 30 */     if (sender instanceof Player) { player = (Player)sender; }
/* 31 */     else { sender.sendMessage("Questo comando può essere usato solo da un giocatore.");
/* 32 */       return true; }
/*    */ 
/*    */     
/* 35 */     Inventory inventory = Bukkit.createInventory(null, 27, 
/* 36 */         Component.text("Oggetti", (TextColor)NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false));
/* 37 */     ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
/* 38 */     ItemMeta fillerMeta = filler.getItemMeta();
/* 39 */     fillerMeta.displayName((Component)Component.text(" "));
/* 40 */     filler.setItemMeta(fillerMeta);
/* 41 */     for (int slot = 0; slot < inventory.getSize(); slot++) {
/* 42 */       inventory.setItem(slot, filler);
/*    */     }
/*    */     
/* 45 */     inventory.setItem(10, this.items.createTaser());
/* 46 */     inventory.setItem(12, this.items.createNightVisionVisor());
/* 47 */     inventory.setItem(14, this.items.createHandcuffs());
/* 48 */     inventory.setItem(16, this.items.createRope());
/* 49 */     inventory.setItem(18, this.items.createTronchesi());
/* 50 */     inventory.setItem(22, this.items.createSmokeGrenade());
/* 51 */     player.openInventory(inventory);
/* 52 */     return true;
/*    */   }
/*    */   
/*    */   @EventHandler
/*    */   public void onClick(InventoryClickEvent event) {
/* 57 */     if (!isObjectsMenu((InventoryEvent)event)) {
/*    */       return;
/*    */     }
/* 60 */     event.setCancelled(true);
/* 61 */     HumanEntity humanEntity = event.getWhoClicked(); if (humanEntity instanceof Player) { Player player = (Player)humanEntity; if (event
/* 62 */         .getRawSlot() >= 0 && event
/* 63 */         .getRawSlot() < event.getView().getTopInventory().getSize()) {
/*    */ 
/*    */ 
/*    */         
/* 67 */         switch (event.getRawSlot()) { case 10: 
/*    */           case 12: 
/*    */           case 14: 
/*    */           case 16: 
/*    */           case 18: 
/*    */           case 22: 
/*    */           default:
/* 74 */             break; }  ItemStack item = null;
/*    */         
/* 76 */         if (item != null)
/* 77 */           player.getInventory().addItem(new ItemStack[] { item }).values()
/* 78 */             .forEach(leftover -> player.getWorld().dropItemNaturally(player.getLocation(), leftover)); 
/*    */         return;
/*    */       }  }
/*    */   
/*    */   } @EventHandler
/*    */   public void onDrag(InventoryDragEvent event) {
/* 84 */     if (isObjectsMenu((InventoryEvent)event)) {
/* 85 */       event.setCancelled(true);
/*    */     }
/*    */   }
/*    */   
/*    */   private boolean isObjectsMenu(InventoryEvent event) {
/* 90 */     return "Oggetti".equals(PlainTextComponentSerializer.plainText().serialize(event.getView().title()));
/*    */   }
/*    */ }


/* Location:              C:\Users\signo\Downloads\0-ArmiAtl.jar!\org\example\ObjectsMenuListener.class
 * Java compiler version: 21 (65.0)
 * JD-Core Version:       1.1.3
 */