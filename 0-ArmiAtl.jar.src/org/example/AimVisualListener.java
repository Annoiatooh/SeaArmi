/*     */ package org.example;
/*     */ import java.util.List;
/*     */ import java.util.Set;
/*     */ import java.util.UUID;
/*     */ import java.util.concurrent.ConcurrentHashMap;
/*     */ import org.bukkit.Bukkit;
/*     */ import org.bukkit.Material;
/*     */ import org.bukkit.NamespacedKey;
/*     */ import org.bukkit.entity.Player;
/*     */ import org.bukkit.event.EventHandler;
/*     */ import org.bukkit.event.EventPriority;
/*     */ import org.bukkit.event.Listener;
/*     */ import org.bukkit.event.player.PlayerItemHeldEvent;
/*     */ import org.bukkit.event.player.PlayerJoinEvent;
/*     */ import org.bukkit.event.player.PlayerQuitEvent;
/*     */ import org.bukkit.event.player.PlayerToggleSneakEvent;
/*     */ import org.bukkit.inventory.ItemStack;
/*     */ import org.bukkit.inventory.meta.CrossbowMeta;
/*     */ import org.bukkit.inventory.meta.ItemMeta;
/*     */ import org.bukkit.persistence.PersistentDataType;
/*     */ import org.bukkit.plugin.Plugin;
/*     */ import org.bukkit.potion.PotionEffect;
/*     */ import org.bukkit.potion.PotionEffectType;
/*     */ 
/*     */ final class AimVisualListener implements Listener {
/*  26 */   private static final Set<Integer> GUN_TYPES = Set.of(Integer.valueOf(2), Integer.valueOf(5), Integer.valueOf(6), Integer.valueOf(8), Integer.valueOf(9), Integer.valueOf(17), Integer.valueOf(18), Integer.valueOf(24), Integer.valueOf(25));
/*     */   
/*     */   private final Plugin plugin;
/*     */   private final NamespacedKey gunTypeKey;
/*     */   private final NamespacedKey aimingKey;
/*  31 */   private final Set<UUID> aimingPlayers = ConcurrentHashMap.newKeySet();
/*     */   
/*     */   AimVisualListener(Plugin plugin) {
/*  34 */     this.plugin = plugin;
/*  35 */     this.gunTypeKey = new NamespacedKey(plugin, "tipo_arma");
/*  36 */     this.aimingKey = new NamespacedKey(plugin, "mirino");
/*     */   }
/*     */   
/*     */   @EventHandler(priority = EventPriority.MONITOR)
/*     */   public void onSneak(PlayerToggleSneakEvent event) {
/*  41 */     Player player = event.getPlayer();
/*  42 */     if (event.isSneaking()) {
/*  43 */       ItemStack mainHand = player.getInventory().getItemInMainHand();
/*     */ 
/*     */       
/*  46 */       ItemStack gun = isAimItem(mainHand) ? player.getInventory().getItemInOffHand() : mainHand;
/*  47 */       if (isBarrett(gun)) {
/*  48 */         player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 999999, 3, false, false, false));
/*     */       } else {
/*     */         
/*  51 */         player.removePotionEffect(PotionEffectType.SLOWNESS);
/*     */       } 
/*     */     } else {
/*  54 */       player.removePotionEffect(PotionEffectType.SLOWNESS);
/*     */     } 
/*  56 */     scheduleAimSync(event.getPlayer());
/*     */   }
/*     */   
/*     */   @EventHandler(priority = EventPriority.MONITOR)
/*     */   public void onHotbarChange(PlayerItemHeldEvent event) {
/*  61 */     scheduleAimSync(event.getPlayer());
/*     */   }
/*     */   
/*     */   @EventHandler(priority = EventPriority.MONITOR)
/*     */   public void onJoin(PlayerJoinEvent event) {
/*  66 */     Player player = event.getPlayer();
/*  67 */     Bukkit.getScheduler().runTask(this.plugin, () -> {
/*     */           if (isAimItem(player.getInventory().getItemInMainHand()) && isArmiAtlGun(player.getInventory().getItemInOffHand())) {
/*     */             clearAimVisual(player);
/*     */             player.getInventory().setItemInMainHand(player.getInventory().getItemInOffHand());
/*     */             player.getInventory().setItemInOffHand(new ItemStack(Material.AIR));
/*     */             player.removePotionEffect(PotionEffectType.SLOWNESS);
/*     */           } 
/*     */         });
/*     */   }
/*     */ 
/*     */   
/*     */   @EventHandler(priority = EventPriority.MONITOR)
/*     */   public void onQuit(PlayerQuitEvent event) {
/*  80 */     this.aimingPlayers.remove(event.getPlayer().getUniqueId());
/*  81 */     clearAimVisual(event.getPlayer());
/*     */   }
/*     */   
/*     */   private void scheduleAimSync(Player player) {
/*  85 */     Bukkit.getScheduler().runTask(this.plugin, () -> syncAimVisual(player));
/*     */   }
/*     */   
/*     */   private void syncAimVisual(Player player) {
/*  89 */     if (!player.isOnline()) {
/*     */       return;
/*     */     }
/*     */     
/*  93 */     ItemStack mainHand = player.getInventory().getItemInMainHand();
/*  94 */     ItemStack offHand = player.getInventory().getItemInOffHand();
/*  95 */     UUID playerId = player.getUniqueId();
/*  96 */     if (player.isSneaking() && isAimItem(mainHand) && isArmiAtlGun(offHand)) {
/*  97 */       setAimedVisual(offHand);
/*  98 */       this.aimingPlayers.add(playerId);
/*  99 */     } else if (this.aimingPlayers.remove(playerId)) {
/* 100 */       clearAimVisual(player);
/*     */     } 
/*     */   }
/*     */   
/*     */   private boolean isAimItem(ItemStack item) {
/* 105 */     if (item == null || item.getType() != Material.CROSSBOW || !item.hasItemMeta()) {
/* 106 */       return false;
/*     */     }
/* 108 */     ItemMeta meta = item.getItemMeta();
/* 109 */     return (((Integer)meta.getPersistentDataContainer().getOrDefault(this.aimingKey, PersistentDataType.INTEGER, Integer.valueOf(0))).intValue() == 1);
/*     */   }
/*     */   
/*     */   private boolean isArmiAtlGun(ItemStack item) {
/* 113 */     if (item == null || item.getType() != Material.CROSSBOW || !item.hasItemMeta()) {
/* 114 */       return false;
/*     */     }
/*     */     
/* 117 */     ItemMeta meta = item.getItemMeta();
/* 118 */     Integer gunType = (Integer)meta.getPersistentDataContainer().get(this.gunTypeKey, PersistentDataType.INTEGER);
/* 119 */     if (gunType != null && GUN_TYPES.contains(gunType)) {
/* 120 */       return true;
/*     */     }
/* 122 */     return (meta.hasCustomModelData() && GUN_TYPES.contains(Integer.valueOf(meta.getCustomModelData())));
/*     */   }
/*     */   
/*     */   private boolean isBarrett(ItemStack item) {
/* 126 */     if (item == null || item.getType() != Material.CROSSBOW || !item.hasItemMeta()) {
/* 127 */       return false;
/*     */     }
/* 129 */     return (((Integer)item.getItemMeta().getPersistentDataContainer().getOrDefault(this.gunTypeKey, PersistentDataType.INTEGER, 
/* 130 */         Integer.valueOf(0))).intValue() == 2);
/*     */   }
/*     */   
/*     */   private void setAimedVisual(ItemStack gun) {
/* 134 */     ItemMeta itemMeta = gun.getItemMeta();
/* 135 */     if (itemMeta instanceof CrossbowMeta) { CrossbowMeta crossbowMeta = (CrossbowMeta)itemMeta; if (!crossbowMeta.hasChargedProjectiles()) {
/*     */ 
/*     */ 
/*     */         
/* 139 */         crossbowMeta.addChargedProjectile(new ItemStack(Material.ARROW));
/* 140 */         gun.setItemMeta((ItemMeta)crossbowMeta);
/*     */         return;
/*     */       }  }
/*     */      } private void clearAimVisual(Player player) {
/* 144 */     for (ItemStack item : player.getInventory().getContents()) {
/* 145 */       clearAimedGun(item);
/*     */     }
/* 147 */     clearAimedGun(player.getInventory().getItemInOffHand());
/*     */   }
/*     */   
/*     */   private void clearAimedGun(ItemStack gun) {
/* 151 */     if (!isArmiAtlGun(gun)) {
/*     */       return;
/*     */     }
/*     */     
/* 155 */     ItemMeta itemMeta = gun.getItemMeta();
/* 156 */     if (itemMeta instanceof CrossbowMeta) { CrossbowMeta crossbowMeta = (CrossbowMeta)itemMeta; if (crossbowMeta.hasChargedProjectiles()) {
/*     */ 
/*     */ 
/*     */         
/* 160 */         crossbowMeta.setChargedProjectiles(List.of());
/* 161 */         gun.setItemMeta((ItemMeta)crossbowMeta);
/*     */         return;
/*     */       }  }
/*     */   
/*     */   }
/*     */ }


/* Location:              C:\Users\signo\Downloads\0-ArmiAtl.jar!\org\example\AimVisualListener.class
 * Java compiler version: 21 (65.0)
 * JD-Core Version:       1.1.3
 */