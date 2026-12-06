/*     */ package org.example;
/*     */ 
/*     */ import java.lang.reflect.Field;
/*     */ import java.lang.reflect.InvocationTargetException;
/*     */ import java.lang.reflect.Method;
/*     */ import java.util.Map;
/*     */ import java.util.Set;
/*     */ import java.util.UUID;
/*     */ import java.util.concurrent.ConcurrentHashMap;
/*     */ import java.util.concurrent.ThreadLocalRandom;
/*     */ import java.util.logging.Level;
/*     */ import net.kyori.adventure.text.Component;
/*     */ import net.kyori.adventure.text.format.NamedTextColor;
/*     */ import net.kyori.adventure.text.format.TextColor;
/*     */ import net.kyori.adventure.text.format.TextDecoration;
/*     */ import org.bukkit.Bukkit;
/*     */ import org.bukkit.FluidCollisionMode;
/*     */ import org.bukkit.Location;
/*     */ import org.bukkit.Material;
/*     */ import org.bukkit.NamespacedKey;
/*     */ import org.bukkit.block.Block;
/*     */ import org.bukkit.block.data.BlockData;
/*     */ import org.bukkit.command.Command;
/*     */ import org.bukkit.command.CommandSender;
/*     */ import org.bukkit.entity.Entity;
/*     */ import org.bukkit.entity.LivingEntity;
/*     */ import org.bukkit.entity.Player;
/*     */ import org.bukkit.inventory.Inventory;
/*     */ import org.bukkit.inventory.ItemStack;
/*     */ import org.bukkit.inventory.meta.CrossbowMeta;
/*     */ import org.bukkit.inventory.meta.ItemMeta;
/*     */ import org.bukkit.persistence.PersistentDataType;
/*     */ import org.bukkit.plugin.Plugin;
/*     */ import org.bukkit.scheduler.BukkitTask;
/*     */ import org.bukkit.util.RayTraceResult;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public final class MainPm12Patch
/*     */ {
/*  71 */   private static final Map<UUID, BukkitTask> FIRE_TASKS = new ConcurrentHashMap<>();
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public static boolean handlePm12Command(Main main, CommandSender commandSender, Command command, String[] stringArray) {
/*  80 */     if (commandSender instanceof Player) {
/*  81 */       Player player = (Player)commandSender;
/*  82 */       if (stringArray.length != 0) {
/*     */ 
/*     */ 
/*     */         
/*  86 */         if (!player.hasPermission("staff.armi")) {
/*  87 */           return false;
/*     */         }
/*  89 */         if (command.getName().equalsIgnoreCase("getgun") && (stringArray[0].equalsIgnoreCase("pm12") || stringArray[0].equalsIgnoreCase("pm-12"))) {
/*  90 */           player.getInventory().addItem(new ItemStack[] { createPm12(main) });
/*  91 */           return true;
/*     */         } 
/*  93 */         if (command.getName().equalsIgnoreCase("getammo") && (stringArray[0].equalsIgnoreCase("mag_pm12") || stringArray[0].equalsIgnoreCase("mag_pm-12"))) {
/*  94 */           player.getInventory().addItem(new ItemStack[] { createPm12Magazine(main) });
/*  95 */           return true;
/*     */         } 
/*  97 */         return false;
/*     */       } 
/*     */     } 
/*     */     return false; } public static void addPm12ToGui(Main main, Inventory inventory) {
/* 101 */     inventory.setItem(16, createPm12(main));
/*     */   }
/*     */   
/*     */   public static void addPm12MagazineToGui(Main main, Inventory inventory) {
/* 105 */     inventory.setItem(17, createPm12Magazine(main));
/*     */   }
/*     */   
/*     */   private static ItemStack createPm12(Main main) {
/*     */     try {
/* 110 */       Method method = Main.class.getDeclaredMethod("createGun", new Class[] { String.class, int.class });
/* 111 */       method.setAccessible(true);
/* 112 */       ItemStack itemStack = (ItemStack)method.invoke(main, new Object[] { "PM-12", Integer.valueOf(4) });
/* 113 */       ItemMeta itemMeta = itemStack.getItemMeta();
/* 114 */       itemMeta.displayName(Component.text("PM-12", (TextColor)NamedTextColor.GOLD).decoration(TextDecoration.ITALIC, false));
/* 115 */       itemMeta.getPersistentDataContainer().set(new NamespacedKey((Plugin)main, "tipo_arma"), PersistentDataType.INTEGER, 
/* 116 */           Integer.valueOf(25));
/* 117 */       itemStack.setItemMeta(itemMeta);
/* 118 */       return itemStack;
/*     */     }
/* 120 */     catch (ReflectiveOperationException reflectiveOperationException) {
/* 121 */       throw new IllegalStateException("Cannot create PM-12", reflectiveOperationException);
/*     */     } 
/*     */   }
/*     */   
/*     */   private static ItemStack createPm12Magazine(Main main) {
/*     */     try {
/* 127 */       Method method = Main.class.getDeclaredMethod("createMag", new Class[] { String.class, int.class, int.class, int.class });
/* 128 */       method.setAccessible(true);
/* 129 */       return (ItemStack)method.invoke(main, new Object[] { "Caricatore PM-12", Integer.valueOf(0), Integer.valueOf(30), Integer.valueOf(395) });
/*     */     }
/* 131 */     catch (ReflectiveOperationException reflectiveOperationException) {
/* 132 */       throw new IllegalStateException("Cannot create PM-12 magazine", reflectiveOperationException);
/*     */     } 
/*     */   }
/*     */   
/*     */   public static void handleMagExtraction(Main main, Player player, ItemStack itemStack) {
/*     */     try {
/* 138 */       invoke(main, "flushAimingAmmo", new Class[] { Player.class }, new Object[] { player });
/* 139 */       ItemMeta itemMeta = itemStack.getItemMeta();
/* 140 */       if (itemMeta == null) {
/*     */         return;
/*     */       }
/* 143 */       NamespacedKey namespacedKey = key(main, "hasMagKey");
/* 144 */       if (((Integer)itemMeta.getPersistentDataContainer().getOrDefault(namespacedKey, PersistentDataType.INTEGER, Integer.valueOf(0))).intValue() != 1) {
/*     */         return;
/*     */       }
/* 147 */       NamespacedKey namespacedKey2 = key(main, "shotsKey");
/* 148 */       NamespacedKey namespacedKey3 = key(main, "magTypeKey");
/* 149 */       int n = ((Integer)itemMeta.getPersistentDataContainer().getOrDefault(namespacedKey2, PersistentDataType.INTEGER, Integer.valueOf(0))).intValue();
/* 150 */       String string = (String)itemMeta.getPersistentDataContainer().get(namespacedKey3, PersistentDataType.STRING);
/* 151 */       itemMeta.getPersistentDataContainer().set(namespacedKey, PersistentDataType.INTEGER, Integer.valueOf(0));
/* 152 */       itemStack.setItemMeta(itemMeta);
/* 153 */       invoke(main, "updateGunLore", new Class[] { ItemStack.class }, new Object[] { itemStack });
/* 154 */       int n2 = 17;
/* 155 */       int n3 = 394;
/* 156 */       if (string != null) {
/* 157 */         if (string.contains("PM-12")) {
/* 158 */           n2 = 30;
/* 159 */           n3 = 395;
/* 160 */         } else if (string.contains("92FS")) {
/* 161 */           n2 = 15;
/* 162 */         } else if (string.contains("Barrett")) {
/* 163 */           n2 = 10;
/* 164 */           n3 = 396;
/* 165 */         } else if (string.contains("MP5") || string.contains("PMX") || string.contains("M4")) {
/* 166 */           n2 = 30;
/* 167 */           n3 = 395;
/*     */         } 
/*     */       }
/* 170 */       Method method = Main.class.getDeclaredMethod("createMag", new Class[] { String.class, int.class, int.class, int.class });
/* 171 */       method.setAccessible(true);
/* 172 */       ItemStack itemStack2 = (ItemStack)method.invoke(main, new Object[] { (string != null) ? string : "Caricatore", Integer.valueOf(n), Integer.valueOf(n2), Integer.valueOf(n3) });
/* 173 */       player.getInventory().addItem(new ItemStack[] { itemStack2 });
/* 174 */       invoke(main, "updateAmmoActionBar", new Class[] { Player.class }, new Object[] { player });
/* 175 */       player.playSound(player.getLocation(), "weapons.reloadmagout", 1.0F, 1.0F);
/*     */     }
/* 177 */     catch (ReflectiveOperationException reflectiveOperationException) {
/* 178 */       main.getLogger().log(Level.SEVERE, "Could not extract magazine.", reflectiveOperationException);
/*     */     } 
/*     */   }
/*     */   
/*     */   public static int magazineCapacity(Main main, String string) {
/* 183 */     if (string == null) {
/* 184 */       return 17;
/*     */     }
/* 186 */     if (string.contains("Barrett")) {
/* 187 */       return 10;
/*     */     }
/* 189 */     if (string.contains("92FS")) {
/* 190 */       return 15;
/*     */     }
/* 192 */     if (string.contains("PM-12") || string.contains("MP5") || string.contains("PMX") || string.contains("M4")) {
/* 193 */       return 30;
/*     */     }
/* 195 */     return 17;
/*     */   }
/*     */   
/*     */   private static NamespacedKey key(Main main, String string) throws ReflectiveOperationException {
/* 199 */     Field field = Main.class.getDeclaredField(string);
/* 200 */     field.setAccessible(true);
/* 201 */     return (NamespacedKey)field.get(main);
/*     */   }
/*     */   
/*     */   public static void startAutomaticFire(Main main, Player player) {
/* 205 */     UUID uUID = player.getUniqueId();
/* 206 */     BukkitTask bukkitTask = FIRE_TASKS.get(uUID);
/* 207 */     if (bukkitTask != null && !bukkitTask.isCancelled()) {
/*     */       return;
/*     */     }
/*     */     try {
/* 211 */       ItemStack itemStack = player.getInventory().getItemInOffHand();
/* 212 */       int n = gunType(main, itemStack);
/* 213 */       if (!isAutomaticGunType(n)) {
/*     */         return;
/*     */       }
/* 216 */       fireAutomaticShot(main, player);
/* 217 */       if (!player.isOnline() || !player.isSneaking() || !isAiming(main, player.getInventory().getItemInMainHand()) || !hasLoadedRounds(main, player, itemStack)) {
/*     */         return;
/*     */       }
/* 220 */       BukkitTask bukkitTask2 = Bukkit.getScheduler().runTaskTimer((Plugin)main, () -> {
/*     */             try {
/*     */               if (!player.isOnline() || !player.isSneaking() || !isAiming(main, player.getInventory().getItemInMainHand())) {
/*     */                 cancelAutomaticFire(uUID);
/*     */                 
/*     */                 return;
/*     */               } 
/*     */               
/*     */               ItemStack currentGun = player.getInventory().getItemInOffHand();
/*     */               if (gunType(main, currentGun) != n || !hasLoadedRounds(main, player, currentGun)) {
/*     */                 cancelAutomaticFire(uUID);
/*     */                 return;
/*     */               } 
/*     */               fireAutomaticShot(main, player);
/* 234 */             } catch (ReflectiveOperationException reflectiveOperationException) {
/*     */               main.getLogger().log(Level.SEVERE, "Automatic fire failed.", reflectiveOperationException);
/*     */               cancelAutomaticFire(uUID);
/*     */             } 
/*     */           }1L, 1L);
/* 239 */       FIRE_TASKS.put(uUID, bukkitTask2);
/*     */     }
/* 241 */     catch (ReflectiveOperationException reflectiveOperationException) {
/* 242 */       main.getLogger().log(Level.SEVERE, "Could not start automatic fire.", reflectiveOperationException);
/*     */     } 
/*     */   }
/*     */   
/*     */   private static void fireAutomaticShot(Main main, Player player) throws ReflectiveOperationException {
/* 247 */     ItemStack gun = player.getInventory().getItemInOffHand();
/* 248 */     int ammoBefore = ((Integer)invoke(main, "getGunAmmo", new Class[] { Player.class, ItemStack.class }, new Object[] { player, gun })).intValue();
/*     */     
/* 250 */     invoke(main, "handleWeaponFire", new Class[] { Player.class }, new Object[] { player });
/* 251 */     ItemStack aimItem = player.getInventory().getItemInMainHand();
/* 252 */     ItemStack currentGun = player.getInventory().getItemInOffHand();
/* 253 */     int ammoAfter = ((Integer)invoke(main, "getGunAmmo", new Class[] { Player.class, ItemStack.class }, new Object[] { player, currentGun })).intValue();
/*     */     
/* 255 */     if (ammoAfter < ammoBefore && player.isOnline() && player.isSneaking() && 
/* 256 */       isAiming(main, aimItem) && 
/* 257 */       isAutomaticGunType(gunType(main, currentGun))) {
/* 258 */       ItemMeta gunMeta = currentGun.getItemMeta();
/* 259 */       if (gunMeta instanceof CrossbowMeta) { CrossbowMeta crossbowMeta = (CrossbowMeta)gunMeta; if (!crossbowMeta.hasChargedProjectiles()) {
/* 260 */           crossbowMeta.addChargedProjectile(new ItemStack(Material.ARROW));
/* 261 */           currentGun.setItemMeta((ItemMeta)crossbowMeta);
/*     */         }  }
/*     */     
/*     */     } 
/*     */   }
/*     */   public static void handleCloseRangeFire(Main main, Player player) {
/*     */     try {
/* 268 */       if (isAiming(main, player.getInventory().getItemInMainHand()) && isAutomaticGunType(gunType(main, player.getInventory().getItemInOffHand()))) {
/* 269 */         startAutomaticFire(main, player);
/*     */       } else {
/* 271 */         invoke(main, "handleWeaponFire", new Class[] { Player.class }, new Object[] { player });
/*     */       }
/*     */     
/* 274 */     } catch (ReflectiveOperationException reflectiveOperationException) {
/* 275 */       main.getLogger().log(Level.SEVERE, "Close-range weapon fire failed.", reflectiveOperationException);
/*     */     } 
/*     */   }
/*     */   
/*     */   public static void cancelAutomaticFire(UUID uUID) {
/* 280 */     BukkitTask bukkitTask = FIRE_TASKS.remove(uUID);
/* 281 */     if (bukkitTask != null && !bukkitTask.isCancelled()) {
/* 282 */       bukkitTask.cancel();
/*     */     }
/*     */   }
/*     */   
/*     */   public static boolean isKnownGunType(Main main, int n) {
/* 287 */     return (n == 2 || n == 5 || n == 6 || n == 8 || n == 9 || n == 17 || n == 18 || n == 24 || n == 25);
/*     */   }
/*     */   
/*     */   public static boolean isAutomaticGunType(int n) {
/* 291 */     return (n == 5 || n == 9 || n == 17 || n == 25);
/*     */   }
/*     */   
/*     */   public static double fireCooldown(int n) {
/* 295 */     switch (n) { case 2: case 5: case 17: case 9: case 25: case 6: case 8: case 18: case 24:  }  return 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */       
/* 302 */       0.8D;
/*     */   }
/*     */ 
/*     */   
/*     */   public static void breakHitGlass(Main main, Player player) {
/* 307 */     Location location = player.getEyeLocation();
/* 308 */     Location location2 = location.clone().add(location.getDirection().normalize().multiply(0.5D));
/* 309 */     RayTraceResult rayTraceResult = player.getWorld().rayTrace(location2, location.getDirection().normalize(), 50.0D, FluidCollisionMode.NEVER, true, 0.2D, entity -> (entity != player && !(entity instanceof org.bukkit.entity.Item) && !(entity instanceof org.bukkit.entity.ItemDisplay)));
/* 310 */     RayTraceResult rayTraceResult2 = player.getWorld().rayTraceBlocks(location2, location.getDirection().normalize(), 50.0D);
/* 311 */     if (rayTraceResult2 == null || rayTraceResult2.getHitBlock() == null) {
/*     */       return;
/*     */     }
/* 314 */     if (rayTraceResult != null && location2.toVector().distance(rayTraceResult.getHitPosition()) < location2.toVector().distance(rayTraceResult2.getHitPosition())) {
/*     */       return;
/*     */     }
/* 317 */     Block block = rayTraceResult2.getHitBlock();
/* 318 */     if (!isGlass(block.getType())) {
/*     */       return;
/*     */     }
/* 321 */     BlockData blockData = block.getBlockData().clone();
/* 322 */     block.setType(Material.AIR, false);
/* 323 */     Bukkit.getScheduler().runTaskLater((Plugin)main, () -> { if (block.getWorld().isChunkLoaded(block.getX() >> 4, block.getZ() >> 4) && block.getType() == Material.AIR) block.setBlockData(blockData, false);  }400L);
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public static boolean overrideDamage(Main main, Player player, LivingEntity livingEntity, int n) {
/*     */     double d;
/* 335 */     if (n == 5) {
/* 336 */       d = 4.0D;
/* 337 */     } else if (n == 25) {
/* 338 */       d = 8.0D;
/*     */     } else {
/* 340 */       return false;
/*     */     } 
/*     */     try {
/* 343 */       Field field = Main.class.getDeclaredField("projectileDamage");
/* 344 */       field.setAccessible(true);
/* 345 */       Set<UUID> set = (Set)field.get(main);
/* 346 */       UUID uUID = player.getUniqueId();
/* 347 */       set.add(uUID);
/*     */       try {
/* 349 */         livingEntity.damage(d, (Entity)player);
/*     */       } finally {
/*     */         
/* 352 */         set.remove(uUID);
/*     */       }
/*     */     
/* 355 */     } catch (ReflectiveOperationException reflectiveOperationException) {
/* 356 */       throw new IllegalStateException("Could not mark weapon damage event.", reflectiveOperationException);
/*     */     } 
/* 358 */     return true;
/*     */   }
/*     */   
/*     */   public static boolean isPm12MagazineCompatible(String string, String string2) {
/* 362 */     return (string.contains("PM-12") && string2.contains("PM-12"));
/*     */   }
/*     */   
/*     */   public static void applyRecoil(Main main, Player player, int n) {
/* 366 */     if (!isAutomaticGunType(n)) {
/*     */       return;
/*     */     }
/* 369 */     Location location = player.getLocation();
/* 370 */     float f = (n == 25) ? 0.7F : 0.25F;
/* 371 */     float f2 = (n == 25) ? 1.0F : 0.55F;
/* 372 */     float f3 = ThreadLocalRandom.current().nextBoolean() ? f : -f;
/* 373 */     player.setRotation(location.getYaw() + f3, (float)Math.max(-90.0D, (location.getPitch() - f2)));
/*     */   }
/*     */   
/*     */   private static boolean isGlass(Material material) {
/* 377 */     String string = material.name();
/* 378 */     return (material == Material.GLASS || string.endsWith("_GLASS") || string.endsWith("_GLASS_PANE"));
/*     */   }
/*     */   
/*     */   private static int gunType(Main main, ItemStack itemStack) throws ReflectiveOperationException {
/* 382 */     return ((Integer)invoke(main, "getGunType", new Class[] { ItemStack.class }, new Object[] { itemStack })).intValue();
/*     */   }
/*     */   
/*     */   private static boolean isAiming(Main main, ItemStack itemStack) throws ReflectiveOperationException {
/* 386 */     return ((Boolean)invoke(main, "isAiming", new Class[] { ItemStack.class }, new Object[] { itemStack })).booleanValue();
/*     */   }
/*     */   
/*     */   private static boolean hasLoadedRounds(Main main, Player player, ItemStack itemStack) throws ReflectiveOperationException {
/* 390 */     return ((Boolean)invoke(main, "hasLoadedRounds", new Class[] { Player.class, ItemStack.class }, new Object[] { player, itemStack })).booleanValue();
/*     */   }
/*     */   
/*     */   private static Object invoke(Main main, String string, Class<?>[] classArray, Object... objectArray) throws ReflectiveOperationException {
/* 394 */     Method method = Main.class.getDeclaredMethod(string, classArray);
/* 395 */     method.setAccessible(true);
/*     */     try {
/* 397 */       return method.invoke(main, objectArray);
/*     */     }
/* 399 */     catch (InvocationTargetException invocationTargetException) {
/* 400 */       Throwable throwable = invocationTargetException.getCause();
/* 401 */       if (throwable instanceof RuntimeException) {
/* 402 */         RuntimeException runtimeException = (RuntimeException)throwable;
/* 403 */         throw runtimeException;
/*     */       } 
/* 405 */       throw new ReflectiveOperationException("Invocation failed: " + string, throwable);
/*     */     } 
/*     */   }
/*     */ }


/* Location:              C:\Users\signo\Downloads\0-ArmiAtl.jar!\org\example\MainPm12Patch.class
 * Java compiler version: 21 (65.0)
 * JD-Core Version:       1.1.3
 */