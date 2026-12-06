/*     */ package org.example;
/*     */ import java.time.Duration;
/*     */ import java.util.List;
/*     */ import java.util.Map;
/*     */ import java.util.Set;
/*     */ import java.util.UUID;
/*     */ import java.util.concurrent.ConcurrentHashMap;
/*     */ import net.kyori.adventure.text.Component;
/*     */ import net.kyori.adventure.text.format.NamedTextColor;
/*     */ import net.kyori.adventure.text.format.TextColor;
/*     */ import net.kyori.adventure.title.Title;
/*     */ import org.bukkit.Bukkit;
/*     */ import org.bukkit.FluidCollisionMode;
/*     */ import org.bukkit.Location;
/*     */ import org.bukkit.Material;
/*     */ import org.bukkit.NamespacedKey;
/*     */ import org.bukkit.Particle;
/*     */ import org.bukkit.SoundCategory;
/*     */ import org.bukkit.entity.Entity;
/*     */ import org.bukkit.entity.Player;
/*     */ import org.bukkit.entity.Projectile;
/*     */ import org.bukkit.event.Event;
/*     */ import org.bukkit.event.EventHandler;
/*     */ import org.bukkit.event.EventPriority;
/*     */ import org.bukkit.event.Listener;
/*     */ import org.bukkit.event.block.Action;
/*     */ import org.bukkit.event.entity.EntityDamageByEntityEvent;
/*     */ import org.bukkit.event.entity.EntityShootBowEvent;
/*     */ import org.bukkit.event.entity.PlayerDeathEvent;
/*     */ import org.bukkit.event.player.PlayerAnimationEvent;
/*     */ import org.bukkit.event.player.PlayerDropItemEvent;
/*     */ import org.bukkit.event.player.PlayerInteractEvent;
/*     */ import org.bukkit.event.player.PlayerItemHeldEvent;
/*     */ import org.bukkit.event.player.PlayerJoinEvent;
/*     */ import org.bukkit.event.player.PlayerQuitEvent;
/*     */ import org.bukkit.event.player.PlayerSwapHandItemsEvent;
/*     */ import org.bukkit.event.player.PlayerToggleSneakEvent;
/*     */ import org.bukkit.inventory.EquipmentSlot;
/*     */ import org.bukkit.inventory.ItemStack;
/*     */ import org.bukkit.inventory.PlayerInventory;
/*     */ import org.bukkit.inventory.meta.CrossbowMeta;
/*     */ import org.bukkit.inventory.meta.ItemMeta;
/*     */ import org.bukkit.persistence.PersistentDataType;
/*     */ import org.bukkit.plugin.Plugin;
/*     */ import org.bukkit.potion.PotionEffect;
/*     */ import org.bukkit.potion.PotionEffectType;
/*     */ import org.bukkit.projectiles.ProjectileSource;
/*     */ import org.bukkit.util.RayTraceResult;
/*     */ import org.bukkit.util.Vector;
/*     */ 
/*     */ final class TaserListener implements Listener {
/*     */   private static final String SMOKE_BLOCK_MESSAGE = "Non puoi sparare dentro un fumogeno";
/*     */   private static final int MAX_CHARGES = 4;
/*     */   private static final long SHOT_COOLDOWN_MILLIS = 500L;
/*     */   private static final long STUN_TICKS = 100L;
/*     */   private static final long STUN_MILLIS = 5000L;
/*     */   private static final double RANGE = 10.0D;
/*  58 */   private static final Set<UUID> STUNNED_PLAYERS = ConcurrentHashMap.newKeySet();
/*  59 */   private static final Map<UUID, Long> STUN_EXPIRES_AT = new ConcurrentHashMap<>();
/*     */   
/*     */   private final Plugin plugin;
/*     */   private final AdditionalItemFactory items;
/*     */   private final UtilityItemsListener utilityItems;
/*     */   private final SmanettaCommand smanettaCommand;
/*     */   private final NamespacedKey aimingKey;
/*  66 */   private final Map<UUID, Integer> aimingSlots = new ConcurrentHashMap<>();
/*  67 */   private final Map<UUID, Long> lastShotAt = new ConcurrentHashMap<>();
/*  68 */   private final Map<UUID, ActionBarNotice> actionBarNotices = new ConcurrentHashMap<>();
/*     */ 
/*     */   
/*     */   TaserListener(Plugin plugin, AdditionalItemFactory items, UtilityItemsListener utilityItems, SmanettaCommand smanettaCommand) {
/*  72 */     this.plugin = plugin;
/*  73 */     this.items = items;
/*  74 */     this.utilityItems = utilityItems;
/*  75 */     this.smanettaCommand = smanettaCommand;
/*  76 */     this.aimingKey = new NamespacedKey(plugin, "mirino");
/*  77 */     Bukkit.getScheduler().runTaskTimer(plugin, this::updateActionBars, 0L, 1L);
/*     */   }
/*     */   
/*     */   static boolean isTasered(Player player) {
/*  81 */     Long expiresAt = STUN_EXPIRES_AT.get(player.getUniqueId());
/*  82 */     if (expiresAt == null) {
/*  83 */       return false;
/*     */     }
/*  85 */     if (System.currentTimeMillis() >= expiresAt.longValue()) {
/*  86 */       STUN_EXPIRES_AT.remove(player.getUniqueId(), expiresAt);
/*  87 */       STUNNED_PLAYERS.remove(player.getUniqueId());
/*  88 */       return false;
/*     */     } 
/*  90 */     return STUNNED_PLAYERS.contains(player.getUniqueId());
/*     */   }
/*     */   
/*     */   static boolean isStunned(Player player) {
/*  94 */     return isTasered(player);
/*     */   }
/*     */   
/*     */   @EventHandler(priority = EventPriority.MONITOR)
/*     */   public void onSneak(PlayerToggleSneakEvent event) {
/*  99 */     Player player = event.getPlayer();
/* 100 */     if (event.isSneaking()) {
/* 101 */       startAim(player);
/*     */     } else {
/* 103 */       endAim(player);
/*     */     } 
/*     */   }
/*     */   
/*     */   @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
/*     */   public void onInteract(PlayerInteractEvent event) {
/* 109 */     if (event.getHand() != EquipmentSlot.HAND) {
/* 110 */       if (event.getAction() == Action.LEFT_CLICK_AIR || event.getAction() == Action.LEFT_CLICK_BLOCK || event
/* 111 */         .getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
/* 112 */         ItemStack offhand = event.getItem();
/* 113 */         if (this.items.isType(offhand, "taser") || isAimItem(offhand)) {
/* 114 */           event.setCancelled(true);
/* 115 */           event.setUseItemInHand(Event.Result.DENY);
/* 116 */           event.setUseInteractedBlock(Event.Result.DENY);
/*     */         } 
/*     */       } 
/*     */       
/*     */       return;
/*     */     } 
/* 122 */     Player player = event.getPlayer();
/* 123 */     if (isTasered(player) || UtilityItemsListener.isRestrained(player)) {
/* 124 */       if (event.getAction() == Action.LEFT_CLICK_AIR || event.getAction() == Action.LEFT_CLICK_BLOCK || event
/* 125 */         .getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
/* 126 */         event.setCancelled(true);
/*     */       }
/*     */       
/*     */       return;
/*     */     } 
/* 131 */     if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
/* 132 */       ItemStack held = player.getInventory().getItemInMainHand();
/* 133 */       if (this.items.isType(held, "taser")) {
/* 134 */         event.setCancelled(true);
/* 135 */         event.setUseItemInHand(Event.Result.DENY);
/* 136 */         event.setUseInteractedBlock(Event.Result.DENY);
/* 137 */         reloadOne(player, held);
/*     */       } 
/*     */     } 
/*     */   }
/*     */   
/*     */   @EventHandler(priority = EventPriority.HIGHEST)
/*     */   public void onTaserShoot(EntityShootBowEvent event) {
/* 144 */     if (this.items.isType(event.getBow(), "taser") || isAimItem(event.getBow())) {
/* 145 */       event.setCancelled(true);
/*     */     }
/*     */   }
/*     */   
/*     */   @EventHandler(priority = EventPriority.MONITOR)
/*     */   public void onSwing(PlayerAnimationEvent event) {
/* 151 */     Player player = event.getPlayer();
/* 152 */     UUID playerId = player.getUniqueId();
/* 153 */     if (isTasered(player) || UtilityItemsListener.isRestrained(player) || !this.aimingSlots.containsKey(playerId) || 
/* 154 */       !isAimItem(player.getInventory().getItemInMainHand()) || 
/* 155 */       !this.items.isType(player.getInventory().getItemInOffHand(), "taser")) {
/*     */       return;
/*     */     }
/*     */     
/* 159 */     if (this.utilityItems.blocksShooting(player)) {
/* 160 */       showSmokeBlockedNotice(player);
/* 161 */       MainPm12Patch.cancelAutomaticFire(playerId);
/*     */       
/*     */       return;
/*     */     } 
/* 165 */     long now = System.currentTimeMillis();
/* 166 */     if (now - ((Long)this.lastShotAt.getOrDefault(playerId, Long.valueOf(0L))).longValue() < 500L) {
/*     */       return;
/*     */     }
/* 169 */     this.lastShotAt.put(playerId, Long.valueOf(now));
/* 170 */     this.smanettaCommand.markOfficerAction(player);
/* 171 */     fire(player);
/*     */   }
/*     */   
/*     */   @EventHandler(priority = EventPriority.HIGHEST)
/*     */   public void onHotbarChange(PlayerItemHeldEvent event) {
/* 176 */     Integer aimingSlot = this.aimingSlots.remove(event.getPlayer().getUniqueId());
/* 177 */     if (aimingSlot == null) {
/*     */       return;
/*     */     }
/* 180 */     PlayerInventory inventory = event.getPlayer().getInventory();
/* 181 */     ItemStack taser = inventory.getItemInOffHand();
/* 182 */     if (this.items.isType(taser, "taser")) {
/* 183 */       inventory.setItem(aimingSlot.intValue(), removeAimProjectile(taser));
/* 184 */       inventory.setItemInOffHand(new ItemStack(Material.AIR));
/*     */     } 
/* 186 */     event.getPlayer().removePotionEffect(PotionEffectType.SLOWNESS);
/*     */   }
/*     */   
/*     */   @EventHandler(priority = EventPriority.HIGHEST)
/*     */   public void onSwap(PlayerSwapHandItemsEvent event) {
/* 191 */     if (this.aimingSlots.containsKey(event.getPlayer().getUniqueId()) || this.items
/* 192 */       .isType(event.getMainHandItem(), "taser") || this.items
/* 193 */       .isType(event.getOffHandItem(), "taser") || 
/* 194 */       isAimItem(event.getMainHandItem())) {
/* 195 */       event.setCancelled(true);
/*     */     }
/*     */   }
/*     */   
/*     */   @EventHandler(priority = EventPriority.HIGHEST)
/*     */   public void onDrop(PlayerDropItemEvent event) {
/* 201 */     if (this.items.isType(event.getItemDrop().getItemStack(), "taser") || 
/* 202 */       isAimItem(event.getItemDrop().getItemStack())) {
/* 203 */       event.setCancelled(true);
/*     */     }
/*     */   }
/*     */   
/*     */   @EventHandler(priority = EventPriority.HIGHEST)
/*     */   public void onDamage(EntityDamageByEntityEvent event) {
/* 209 */     Player attacker = attackerOf(event.getDamager());
/* 210 */     if (attacker != null && (isTasered(attacker) || UtilityItemsListener.isRestrained(attacker))) {
/* 211 */       event.setCancelled(true);
/*     */     }
/*     */   }
/*     */   
/*     */   @EventHandler(priority = EventPriority.HIGHEST)
/*     */   public void onDeath(PlayerDeathEvent event) {
/* 217 */     Player player = event.getEntity();
/* 218 */     UUID playerId = player.getUniqueId();
/* 219 */     event.getDrops().removeIf(this::isAimItem);
/* 220 */     endAim(player);
/* 221 */     STUNNED_PLAYERS.remove(playerId);
/* 222 */     STUN_EXPIRES_AT.remove(playerId);
/* 223 */     player.removePotionEffect(PotionEffectType.SLOWNESS);
/* 224 */     player.removePotionEffect(PotionEffectType.BLINDNESS);
/*     */   }
/*     */   
/*     */   @EventHandler(priority = EventPriority.MONITOR)
/*     */   public void onQuit(PlayerQuitEvent event) {
/* 229 */     UUID playerId = event.getPlayer().getUniqueId();
/* 230 */     endAim(event.getPlayer());
/* 231 */     this.actionBarNotices.remove(playerId);
/* 232 */     STUNNED_PLAYERS.remove(playerId);
/* 233 */     STUN_EXPIRES_AT.remove(playerId);
/*     */   }
/*     */   
/*     */   @EventHandler(priority = EventPriority.MONITOR)
/*     */   public void onJoin(PlayerJoinEvent event) {
/* 238 */     Player player = event.getPlayer();
/* 239 */     Bukkit.getScheduler().runTask(this.plugin, () -> {
/*     */           if (player.isOnline() && isAimItem(player.getInventory().getItemInMainHand()) && this.items.isType(player.getInventory().getItemInOffHand(), "taser")) {
/*     */             ItemStack taser = removeAimProjectile(player.getInventory().getItemInOffHand());
/*     */             player.getInventory().setItemInMainHand(taser);
/*     */             player.getInventory().setItemInOffHand(new ItemStack(Material.AIR));
/*     */             player.removePotionEffect(PotionEffectType.SLOWNESS);
/*     */           } 
/*     */         });
/*     */   }
/*     */ 
/*     */   
/*     */   private void startAim(Player player) {
/* 251 */     UUID playerId = player.getUniqueId();
/* 252 */     PlayerInventory inventory = player.getInventory();
/* 253 */     ItemStack taser = inventory.getItemInMainHand();
/* 254 */     if (isTasered(player) || UtilityItemsListener.isRestrained(player) || 
/* 255 */       !this.items.isType(taser, "taser") || this.aimingSlots.containsKey(playerId)) {
/*     */       return;
/*     */     }
/*     */     
/* 259 */     ItemStack offHand = inventory.getItemInOffHand();
/* 260 */     if (!offHand.getType().isAir()) {
/* 261 */       int emptySlot = inventory.firstEmpty();
/* 262 */       if (emptySlot < 0) {
/*     */         return;
/*     */       }
/* 265 */       inventory.setItem(emptySlot, offHand);
/*     */     } 
/*     */     
/* 268 */     int slot = inventory.getHeldItemSlot();
/* 269 */     this.aimingSlots.put(playerId, Integer.valueOf(slot));
/* 270 */     inventory.setItemInOffHand(setAimProjectile(taser));
/* 271 */     inventory.setItem(slot, createAimItem());
/*     */   }
/*     */   
/*     */   private void endAim(Player player) {
/* 275 */     UUID playerId = player.getUniqueId();
/* 276 */     Integer slot = this.aimingSlots.remove(playerId);
/* 277 */     if (slot == null) {
/*     */       return;
/*     */     }
/*     */     
/* 281 */     PlayerInventory inventory = player.getInventory();
/* 282 */     ItemStack taser = inventory.getItemInOffHand();
/* 283 */     if (this.items.isType(taser, "taser")) {
/* 284 */       inventory.setItem(slot.intValue(), removeAimProjectile(taser));
/* 285 */       inventory.setItemInOffHand(new ItemStack(Material.AIR));
/* 286 */     } else if (isAimItem(inventory.getItem(slot.intValue()))) {
/* 287 */       inventory.setItem(slot.intValue(), new ItemStack(Material.AIR));
/*     */     } 
/* 289 */     player.removePotionEffect(PotionEffectType.SLOWNESS);
/*     */   }
/*     */   
/*     */   private void reloadOne(Player player, ItemStack taser) {
/* 293 */     int charges = this.items.charges(taser);
/* 294 */     if (charges >= 4) {
/*     */       return;
/*     */     }
/*     */     
/* 298 */     int dartSlot = findDart(player.getInventory());
/* 299 */     if (dartSlot < 0) {
/* 300 */       showActionBarNotice(player, "Nessun dardo");
/*     */       
/*     */       return;
/*     */     } 
/* 304 */     ItemStack darts = player.getInventory().getItem(dartSlot);
/* 305 */     if (darts.getAmount() == 1) {
/* 306 */       player.getInventory().setItem(dartSlot, new ItemStack(Material.AIR));
/*     */     } else {
/* 308 */       darts.setAmount(darts.getAmount() - 1);
/*     */     } 
/*     */     
/* 311 */     ItemStack reloaded = this.items.createTaser(charges + 1);
/* 312 */     if (this.aimingSlots.containsKey(player.getUniqueId())) {
/* 313 */       reloaded = setAimProjectile(reloaded);
/* 314 */       player.getInventory().setItemInOffHand(reloaded);
/*     */     } else {
/* 316 */       player.getInventory().setItemInMainHand(reloaded);
/*     */     } 
/* 318 */     player.getWorld().playSound(player.getLocation(), "weapons.reloadmagin", SoundCategory.PLAYERS, 1.0F, 1.0F);
/*     */   }
/*     */   
/*     */   private int findDart(PlayerInventory inventory) {
/* 322 */     for (int slot = 0; slot < (inventory.getStorageContents()).length; slot++) {
/* 323 */       if (this.items.isType(inventory.getItem(slot), "dardo_taser")) {
/* 324 */         return slot;
/*     */       }
/*     */     } 
/* 327 */     return -1;
/*     */   }
/*     */   
/*     */   private void fire(Player player) {
/* 331 */     ItemStack taser = player.getInventory().getItemInOffHand();
/* 332 */     int charges = this.items.charges(taser);
/* 333 */     if (charges <= 0) {
/* 334 */       showActionBarNotice(player, "Pistola elettrica scarica");
/* 335 */       player.getWorld().playSound(player.getLocation(), "weapons.empty", SoundCategory.PLAYERS, 1.0F, 1.0F);
/*     */       
/*     */       return;
/*     */     } 
/* 339 */     player.getInventory().setItemInOffHand(setAimProjectile(this.items.createTaser(charges - 1)));
/* 340 */     if (charges == 1) {
/* 341 */       showActionBarNotice(player, "Pistola elettrica scarica");
/*     */     }
/* 343 */     player.getWorld().playSound(player.getLocation(), "minecraft:weapons.taser", SoundCategory.PLAYERS, 1.0F, 1.0F);
/* 344 */     traceShot(player);
/*     */   }
/*     */   
/*     */   private void traceShot(Player shooter) {
/* 348 */     Location eye = shooter.getEyeLocation();
/* 349 */     Vector direction = eye.getDirection().normalize();
/* 350 */     double distance = 10.0D;
/* 351 */     RayTraceResult blockHit = shooter.getWorld().rayTraceBlocks(eye, direction, 10.0D, FluidCollisionMode.NEVER);
/* 352 */     if (blockHit != null) {
/* 353 */       distance = eye.toVector().distance(blockHit.getHitPosition());
/*     */     }
/*     */     
/* 356 */     RayTraceResult entityHit = shooter.getWorld().rayTraceEntities(eye, direction, distance, 0.3D, entity -> {
/*     */           // Byte code:
/*     */           //   0: aload_1
/*     */           //   1: instanceof org/bukkit/entity/Player
/*     */           //   4: ifeq -> 33
/*     */           //   7: aload_1
/*     */           //   8: checkcast org/bukkit/entity/Player
/*     */           //   11: astore_2
/*     */           //   12: aload_2
/*     */           //   13: aload_0
/*     */           //   14: if_acmpeq -> 33
/*     */           //   17: aload_2
/*     */           //   18: invokeinterface getGameMode : ()Lorg/bukkit/GameMode;
/*     */           //   23: getstatic org/bukkit/GameMode.SPECTATOR : Lorg/bukkit/GameMode;
/*     */           //   26: if_acmpeq -> 33
/*     */           //   29: iconst_1
/*     */           //   30: goto -> 34
/*     */           //   33: iconst_0
/*     */           //   34: ireturn
/*     */           // Line number table:
/*     */           //   Java source line number -> byte code offset
/*     */           //   #358	-> 0
/*     */           //   #357	-> 7
/*     */           //   #358	-> 18
/*     */           // Local variable table:
/*     */           //   start	length	slot	name	descriptor
/*     */           //   12	21	2	target	Lorg/bukkit/entity/Player;
/*     */           //   0	35	0	shooter	Lorg/bukkit/entity/Player;
/*     */           //   0	35	1	entity	Lorg/bukkit/entity/Entity;
/*     */         });
/* 359 */     if (entityHit != null) { Entity entity = entityHit.getHitEntity(); if (entity instanceof Player) { Player target = (Player)entity;
/* 360 */         stun(target);
/* 361 */         distance = eye.toVector().distance(entityHit.getHitPosition()); }
/*     */        }
/*     */      double step;
/* 364 */     for (step = 0.8D; step < distance; step += 0.4D) {
/* 365 */       Location particleLocation = eye.clone().add(direction.clone().multiply(step)).subtract(0.0D, 0.15D, 0.0D);
/* 366 */       shooter.getWorld().spawnParticle(Particle.WHITE_SMOKE, particleLocation, 1, 0.0D, 0.0D, 0.0D, 0.0D);
/*     */     } 
/*     */   }
/*     */   
/*     */   private void stun(Player target) {
/* 371 */     UUID playerId = target.getUniqueId();
/* 372 */     long expiresAt = System.currentTimeMillis() + 5000L;
/* 373 */     STUNNED_PLAYERS.add(playerId);
/* 374 */     STUN_EXPIRES_AT.put(playerId, Long.valueOf(expiresAt));
/* 375 */     MainPm12Patch.cancelAutomaticFire(playerId);
/* 376 */     target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 100, 6, false, false, false));
/* 377 */     target.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 100, 0, false, false, false));
/* 378 */     target.showTitle(Title.title(
/* 379 */           (Component)Component.text("⚡ ZzZzZ ⚡", (TextColor)NamedTextColor.YELLOW), 
/* 380 */           (Component)Component.text("Hai ricevuto una scossa elettrica!", (TextColor)NamedTextColor.WHITE), 
/* 381 */           Title.Times.times(Duration.ZERO, Duration.ofSeconds(5L), Duration.ofMillis(300L))));
/*     */     
/* 383 */     Bukkit.getScheduler().runTaskLater(this.plugin, () -> { if (!target.isOnline() || !STUN_EXPIRES_AT.remove(playerId, Long.valueOf(expiresAt))) return;  STUNNED_PLAYERS.remove(playerId); }100L);
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private void updateActionBars() {
/* 392 */     long now = System.currentTimeMillis();
/* 393 */     this.lastShotAt.entrySet().removeIf(entry -> (now - ((Long)entry.getValue()).longValue() >= 500L));
/* 394 */     for (Player player : Bukkit.getOnlinePlayers()) {
/* 395 */       ItemStack held = player.getInventory().getItemInMainHand();
/* 396 */       if (isAimItem(held)) {
/* 397 */         held = player.getInventory().getItemInOffHand();
/*     */       }
/* 399 */       if (!this.items.isType(held, "taser")) {
/*     */         continue;
/*     */       }
/*     */       
/* 403 */       ActionBarNotice notice = this.actionBarNotices.get(player.getUniqueId());
/* 404 */       if (notice != null && notice.expiresAt() > System.currentTimeMillis()) {
/*     */ 
/*     */         
/* 407 */         Component actionBar = "Non puoi sparare dentro un fumogeno".equals(notice.message()) ? AtlantisActionBar.notice(notice.message(), NamedTextColor.RED) : AtlantisActionBar.taserNotice(notice.message(), NamedTextColor.RED);
/* 408 */         player.sendActionBar(actionBar); continue;
/* 409 */       }  if (notice != null) {
/* 410 */         this.actionBarNotices.remove(player.getUniqueId(), notice);
/* 411 */         player.sendActionBar(AtlantisActionBar.taser(this.items.charges(held), 4)); continue;
/*     */       } 
/* 413 */       player.sendActionBar(AtlantisActionBar.taser(this.items.charges(held), 4));
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   private void showActionBarNotice(Player player, String message) {
/* 419 */     this.actionBarNotices.put(player.getUniqueId(), new ActionBarNotice(message, 
/* 420 */           System.currentTimeMillis() + 1000L));
/*     */   }
/*     */   
/*     */   private void showSmokeBlockedNotice(Player player) {
/* 424 */     showActionBarNotice(player, "Non puoi sparare dentro un fumogeno");
/*     */   }
/*     */   
/*     */   private ItemStack createAimItem() {
/* 428 */     ItemStack item = new ItemStack(Material.CROSSBOW);
/* 429 */     ItemMeta meta = item.getItemMeta();
/* 430 */     meta.displayName(Component.text("Mirino", (TextColor)NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
/* 431 */     meta.setCustomModelData(Integer.valueOf(100));
/* 432 */     meta.getPersistentDataContainer().set(this.aimingKey, PersistentDataType.INTEGER, Integer.valueOf(1));
/* 433 */     this.items.tagType(meta, "mirino");
/* 434 */     item.setItemMeta(meta);
/* 435 */     return item;
/*     */   }
/*     */   
/*     */   private boolean isAimItem(ItemStack item) {
/* 439 */     return (item != null && item.getType() == Material.CROSSBOW && item.hasItemMeta() && (((Integer)item
/* 440 */       .getItemMeta().getPersistentDataContainer()
/* 441 */       .getOrDefault(this.aimingKey, PersistentDataType.INTEGER, Integer.valueOf(0))).intValue() == 1 || this.items
/* 442 */       .isType(item, "mirino")));
/*     */   }
/*     */   
/*     */   private ItemStack setAimProjectile(ItemStack taser) {
/* 446 */     ItemMeta itemMeta = taser.getItemMeta();
/* 447 */     if (itemMeta instanceof CrossbowMeta) { CrossbowMeta crossbowMeta = (CrossbowMeta)itemMeta; if (!crossbowMeta.hasChargedProjectiles()) {
/* 448 */         crossbowMeta.addChargedProjectile(new ItemStack(Material.ARROW));
/* 449 */         taser.setItemMeta((ItemMeta)crossbowMeta);
/*     */       }  }
/* 451 */      return taser;
/*     */   }
/*     */   
/*     */   private ItemStack removeAimProjectile(ItemStack taser) {
/* 455 */     ItemMeta itemMeta = taser.getItemMeta();
/* 456 */     if (itemMeta instanceof CrossbowMeta) { CrossbowMeta crossbowMeta = (CrossbowMeta)itemMeta; if (crossbowMeta.hasChargedProjectiles()) {
/* 457 */         crossbowMeta.setChargedProjectiles(List.of());
/* 458 */         taser.setItemMeta((ItemMeta)crossbowMeta);
/*     */       }  }
/* 460 */      return taser;
/*     */   }
/*     */   
/*     */   private Player attackerOf(Entity damager) {
/* 464 */     if (damager instanceof Player) { Player player = (Player)damager;
/* 465 */       return player; }
/*     */     
/* 467 */     if (damager instanceof Projectile) { Projectile projectile = (Projectile)damager; ProjectileSource projectileSource = projectile.getShooter(); if (projectileSource instanceof Player) { Player player = (Player)projectileSource;
/* 468 */         return player; }
/*     */        }
/* 470 */      return null;
/*     */   }
/*     */   private static final class ActionBarNotice extends Record { private final String message; private final long expiresAt;
/* 473 */     private ActionBarNotice(String message, long expiresAt) { this.message = message; this.expiresAt = expiresAt; } public final String toString() { // Byte code:
/*     */       //   0: aload_0
/*     */       //   1: <illegal opcode> toString : (Lorg/example/TaserListener$ActionBarNotice;)Ljava/lang/String;
/*     */       //   6: areturn
/*     */       // Line number table:
/*     */       //   Java source line number -> byte code offset
/*     */       //   #473	-> 0
/*     */       // Local variable table:
/*     */       //   start	length	slot	name	descriptor
/* 473 */       //   0	7	0	this	Lorg/example/TaserListener$ActionBarNotice; } public String message() { return this.message; } public final int hashCode() { // Byte code:
/*     */       //   0: aload_0
/*     */       //   1: <illegal opcode> hashCode : (Lorg/example/TaserListener$ActionBarNotice;)I
/*     */       //   6: ireturn
/*     */       // Line number table:
/*     */       //   Java source line number -> byte code offset
/*     */       //   #473	-> 0
/*     */       // Local variable table:
/*     */       //   start	length	slot	name	descriptor
/*     */       //   0	7	0	this	Lorg/example/TaserListener$ActionBarNotice; } public final boolean equals(Object o) { // Byte code:
/*     */       //   0: aload_0
/*     */       //   1: aload_1
/*     */       //   2: <illegal opcode> equals : (Lorg/example/TaserListener$ActionBarNotice;Ljava/lang/Object;)Z
/*     */       //   7: ireturn
/*     */       // Line number table:
/*     */       //   Java source line number -> byte code offset
/*     */       //   #473	-> 0
/*     */       // Local variable table:
/*     */       //   start	length	slot	name	descriptor
/*     */       //   0	8	0	this	Lorg/example/TaserListener$ActionBarNotice;
/* 473 */       //   0	8	1	o	Ljava/lang/Object; } public long expiresAt() { return this.expiresAt; }
/*     */      }
/*     */ 
/*     */ }


/* Location:              C:\Users\signo\Downloads\0-ArmiAtl.jar!\org\example\TaserListener.class
 * Java compiler version: 21 (65.0)
 * JD-Core Version:       1.1.3
 */