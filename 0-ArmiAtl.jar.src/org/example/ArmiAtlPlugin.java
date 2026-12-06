/*     */ package org.example;
/*     */ 
/*     */ import java.lang.reflect.Field;
/*     */ import java.util.List;
/*     */ import java.util.Locale;
/*     */ import java.util.Map;
/*     */ import java.util.Objects;
/*     */ import java.util.Set;
/*     */ import java.util.logging.Level;
/*     */ import java.util.stream.Collectors;
/*     */ import net.kyori.adventure.text.Component;
/*     */ import net.kyori.adventure.text.format.NamedTextColor;
/*     */ import net.kyori.adventure.text.format.TextColor;
/*     */ import org.bukkit.Bukkit;
/*     */ import org.bukkit.Material;
/*     */ import org.bukkit.NamespacedKey;
/*     */ import org.bukkit.attribute.Attribute;
/*     */ import org.bukkit.command.Command;
/*     */ import org.bukkit.command.CommandSender;
/*     */ import org.bukkit.entity.Entity;
/*     */ import org.bukkit.entity.LivingEntity;
/*     */ import org.bukkit.entity.Player;
/*     */ import org.bukkit.event.Event;
/*     */ import org.bukkit.event.EventHandler;
/*     */ import org.bukkit.event.EventPriority;
/*     */ import org.bukkit.event.block.Action;
/*     */ import org.bukkit.event.entity.EntityDamageByEntityEvent;
/*     */ import org.bukkit.event.player.PlayerInteractEvent;
/*     */ import org.bukkit.event.player.PlayerTeleportEvent;
/*     */ import org.bukkit.event.player.PlayerToggleSneakEvent;
/*     */ import org.bukkit.inventory.EntityEquipment;
/*     */ import org.bukkit.inventory.EquipmentSlot;
/*     */ import org.bukkit.inventory.ItemStack;
/*     */ import org.bukkit.persistence.PersistentDataType;
/*     */ import org.bukkit.plugin.Plugin;
/*     */ 
/*     */ public final class ArmiAtlPlugin extends Main {
/*     */   private MeleeWeaponListener meleeWeaponListener;
/*     */   private AdditionalItemFactory additionalItems;
/*     */   private ObjectsMenuListener objectsMenuListener;
/*     */   private UtilityItemsListener utilityItemsListener;
/*     */   
/*     */   public void onEnable() {
/*  44 */     super.onEnable();
/*     */     try {
/*  46 */       this.firearmCooldownsField = Main.class.getDeclaredField("cooldowns");
/*  47 */       this.firearmCooldownsField.setAccessible(true);
/*  48 */     } catch (ReflectiveOperationException exception) {
/*  49 */       throw new IllegalStateException("Impossibile inizializzare il reset del cooldown dopo il teletrasporto.", exception);
/*     */     } 
/*     */     
/*  52 */     this.gunTypeKey = new NamespacedKey((Plugin)this, "tipo_arma");
/*  53 */     this.hasMagazineKey = new NamespacedKey((Plugin)this, "ha_caricatore");
/*  54 */     this.additionalItems = new AdditionalItemFactory((Plugin)this);
/*  55 */     this.meleeWeaponListener = new MeleeWeaponListener((Plugin)this);
/*  56 */     this.objectsMenuListener = new ObjectsMenuListener(this.additionalItems);
/*  57 */     this.smanettaCommand = new SmanettaCommand((Plugin)this, this.additionalItems);
/*  58 */     this.balaclavaNameplateListener = new BalaclavaNameplateListener((Plugin)this, this.additionalItems);
/*  59 */     this.utilityItemsListener = new UtilityItemsListener((Plugin)this, this.additionalItems, this.smanettaCommand);
/*  60 */     AdminRestraintCommand adminRestraintCommand = new AdminRestraintCommand(this.utilityItemsListener);
/*  61 */     getCommand("armibianche").setExecutor(this::openMeleeWeapons);
/*  62 */     Objects.requireNonNull(this.objectsMenuListener); getCommand("oggetti").setExecutor(this.objectsMenuListener::openMenu);
/*  63 */     getCommand("smanetta").setExecutor(this.smanettaCommand);
/*  64 */     getCommand("adminsmanetta").setExecutor(adminRestraintCommand);
/*  65 */     getCommand("adminscorda").setExecutor(adminRestraintCommand);
/*  66 */     getCommand("passamontagna").setExecutor(this::handleBalaclavaCommand);
/*  67 */     getCommand("passamontagna").setTabCompleter(this::completeBalaclavaCommand);
/*  68 */     getServer().getPluginManager().registerEvents(this.meleeWeaponListener, (Plugin)this);
/*  69 */     getServer().getPluginManager().registerEvents(this.objectsMenuListener, (Plugin)this);
/*  70 */     getServer().getPluginManager().registerEvents(new AimVisualListener((Plugin)this), (Plugin)this);
/*  71 */     getServer().getPluginManager().registerEvents(this.balaclavaNameplateListener, (Plugin)this);
/*  72 */     getServer().getPluginManager().registerEvents(new ArsenalItemsListener(this.additionalItems), (Plugin)this);
/*  73 */     getServer().getPluginManager().registerEvents(new FirearmNameStyleListener((Plugin)this), (Plugin)this);
/*  74 */     getServer().getPluginManager().registerEvents(new TaserListener((Plugin)this, this.additionalItems, this.utilityItemsListener, this.smanettaCommand), (Plugin)this);
/*     */     
/*  76 */     getServer().getPluginManager().registerEvents(this.utilityItemsListener, (Plugin)this);
/*     */   }
/*     */   private SmanettaCommand smanettaCommand; private BalaclavaNameplateListener balaclavaNameplateListener; private Field firearmCooldownsField; private NamespacedKey gunTypeKey; private NamespacedKey hasMagazineKey;
/*     */   
/*     */   public void onDisable() {
/*  81 */     if (this.smanettaCommand != null) {
/*  82 */       this.smanettaCommand.shutdown();
/*     */     }
/*  84 */     if (this.balaclavaNameplateListener != null) {
/*  85 */       this.balaclavaNameplateListener.shutdown();
/*     */     }
/*  87 */     super.onDisable();
/*     */   }
/*     */ 
/*     */   
/*     */   @EventHandler
/*     */   public void onAim(PlayerToggleSneakEvent event) {
/*  93 */     if (event.isSneaking() && UtilityItemsListener.isRestrained(event.getPlayer())) {
/*     */       return;
/*     */     }
/*  96 */     super.onAim(event);
/*     */   }
/*     */   
/*     */   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
/*     */   public void onTeleport(PlayerTeleportEvent event) {
/*     */     try {
/* 102 */       Object cooldownState = this.firearmCooldownsField.get(this);
/* 103 */       if (cooldownState instanceof Map) { Map<?, ?> cooldowns = (Map<?, ?>)cooldownState;
/* 104 */         cooldowns.remove(event.getPlayer().getUniqueId()); }
/*     */       else
/* 106 */       { getLogger().severe("Il cooldown delle armi non è disponibile dopo il teletrasporto."); }
/*     */     
/* 108 */     } catch (IllegalAccessException exception) {
/* 109 */       getLogger().log(Level.SEVERE, "Impossibile azzerare il cooldown dell'arma dopo il teletrasporto.", exception);
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
/* 116 */     if (command.getName().equalsIgnoreCase("gap") && !sender.hasPermission("staff.armi")) {
/* 117 */       sender.sendMessage("Non hai il permesso staff.armi.");
/* 118 */       return true;
/*     */     } 
/*     */     
/* 121 */     if (command.getName().equalsIgnoreCase("getgun") && args.length > 0 && sender
/* 122 */       .hasPermission("staff.armi") && isExcludedFromGetGun(args)) {
/* 123 */       sender.sendMessage("Questo oggetto non è disponibile con /getgun.");
/* 124 */       return true;
/*     */     } 
/*     */     
/* 127 */     if (command.getName().equalsIgnoreCase("getgun") && args.length > 0) {
/* 128 */       String itemName = args[0].toLowerCase();
/* 129 */       if (itemName.equals("manette")) {
/* 130 */         Player player; if (!sender.hasPermission("staff.armi")) {
/* 131 */           sender.sendMessage("Non hai il permesso staff.armi.");
/* 132 */           return true;
/*     */         } 
/* 134 */         if (sender instanceof Player) { player = (Player)sender; }
/* 135 */         else { sender.sendMessage("Solo un giocatore può usare questo comando.");
/* 136 */           return true; }
/*     */ 
/*     */         
/* 139 */         switch (itemName) { case "manette":
/* 140 */             giveItem(player, this.additionalItems.createHandcuffs());
/*     */ 
/*     */             
/* 143 */             return true; }
/*     */          throw new IllegalStateException("Unexpected item: " + itemName);
/*     */       } 
/*     */     } 
/* 147 */     if (command.getName().equalsIgnoreCase("getammo") && args.length > 0 && (args[0]
/* 148 */       .equalsIgnoreCase("dardo_taser") || args[0].equalsIgnoreCase("taser"))) {
/* 149 */       Player player; if (!sender.hasPermission("staff.armi")) {
/* 150 */         sender.sendMessage("Non hai il permesso staff.armi.");
/* 151 */         return true;
/*     */       } 
/* 153 */       if (sender instanceof Player) { player = (Player)sender; }
/* 154 */       else { sender.sendMessage("Solo un giocatore può usare questo comando.");
/* 155 */         return true; }
/*     */       
/* 157 */       giveItem(player, this.additionalItems.createTaserDarts());
/* 158 */       return true;
/*     */     } 
/*     */     
/* 161 */     return super.onCommand(sender, command, label, args);
/*     */   }
/*     */   
/*     */   private boolean isExcludedFromGetGun(String[] args) {
/* 165 */     String itemName = String.join("_", (CharSequence[])args).toLowerCase(Locale.ROOT);
/* 166 */     return Set.of("taser", "pistola_elettrica", "corda", "px4halloween", "px4_halloween", "fumogeno", "visore", "visore_notturno")
/* 167 */       .contains(itemName);
/*     */   }
/*     */   
/*     */   private boolean handleBalaclavaCommand(CommandSender sender, Command command, String label, String[] args) {
/* 171 */     if (!sender.hasPermission("staff.armi")) {
/* 172 */       sender.sendMessage("Non hai il permesso staff.armi.");
/* 173 */       return true;
/*     */     } 
/*     */     
/* 176 */     if (args.length == 1 && args[0].equalsIgnoreCase("get")) {
/* 177 */       Player player; if (sender instanceof Player) { player = (Player)sender; }
/* 178 */       else { sender.sendMessage("Solo un giocatore può usare /passamontagna get.");
/* 179 */         return true; }
/*     */       
/* 181 */       giveBalaclava(player);
/* 182 */       sender.sendMessage((Component)Component.text("Hai ricevuto il passamontagna.", (TextColor)NamedTextColor.GREEN));
/* 183 */       return true;
/*     */     } 
/*     */     
/* 186 */     if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
/* 187 */       Player target = Bukkit.getPlayerExact(args[1]);
/* 188 */       if (target == null) {
/* 189 */         sender.sendMessage((Component)Component.text("Giocatore non trovato o offline.", (TextColor)NamedTextColor.RED));
/* 190 */         return true;
/*     */       } 
/* 192 */       giveBalaclava(target);
/* 193 */       sender.sendMessage((Component)Component.text("Passamontagna dato a " + target.getName() + ".", (TextColor)NamedTextColor.GREEN));
/* 194 */       if (target != sender) {
/* 195 */         target.sendMessage((Component)Component.text("Hai ricevuto un passamontagna.", (TextColor)NamedTextColor.GREEN));
/*     */       }
/* 197 */       return true;
/*     */     } 
/*     */     
/* 200 */     sender.sendMessage((Component)Component.text("Uso: /passamontagna get oppure /passamontagna give <giocatore>", (TextColor)NamedTextColor.YELLOW));
/*     */     
/* 202 */     return true;
/*     */   }
/*     */   
/*     */   private List<String> completeBalaclavaCommand(CommandSender sender, Command command, String alias, String[] args) {
/* 206 */     if (!sender.hasPermission("staff.armi")) {
/* 207 */       return List.of();
/*     */     }
/* 209 */     if (args.length == 1) {
/* 210 */       String prefix = args[0].toLowerCase(Locale.ROOT);
/* 211 */       return (List<String>)List.of("get", "give").stream().filter(option -> option.startsWith(prefix))
/* 212 */         .collect(Collectors.toList());
/*     */     } 
/* 214 */     if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
/* 215 */       String prefix = args[1].toLowerCase(Locale.ROOT);
/* 216 */       return (List<String>)Bukkit.getOnlinePlayers().stream().map(Player::getName)
/* 217 */         .filter(name -> name.toLowerCase(Locale.ROOT).startsWith(prefix))
/* 218 */         .collect(Collectors.toList());
/*     */     } 
/* 220 */     return List.of();
/*     */   }
/*     */   
/*     */   private void giveBalaclava(Player player) {
/* 224 */     ItemStack item = this.additionalItems.createBalaclava();
/* 225 */     if (player.getInventory().firstEmpty() == -1) {
/* 226 */       player.getWorld().dropItemNaturally(player.getLocation(), item);
/*     */     } else {
/* 228 */       player.getInventory().addItem(new ItemStack[] { item });
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   @EventHandler(priority = EventPriority.HIGHEST)
/*     */   public void onInteract(PlayerInteractEvent event) {
/* 235 */     Player player = event.getPlayer();
/* 236 */     if (TaserListener.isTasered(player) || UtilityItemsListener.isRestrained(player)) {
/* 237 */       event.setCancelled(true);
/*     */ 
/*     */       
/*     */       return;
/*     */     } 
/*     */ 
/*     */     
/* 244 */     boolean clickAction = (event.getAction() == Action.LEFT_CLICK_AIR || event.getAction() == Action.LEFT_CLICK_BLOCK || event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK);
/* 245 */     if (clickAction && event.getHand() == EquipmentSlot.OFF_HAND && (this.additionalItems
/* 246 */       .isType(event.getItem(), "taser") || this.additionalItems
/* 247 */       .isType(event.getItem(), "mirino"))) {
/* 248 */       event.setCancelled(true);
/* 249 */       event.setUseItemInHand(Event.Result.DENY);
/* 250 */       event.setUseInteractedBlock(Event.Result.DENY);
/*     */       return;
/*     */     } 
/* 253 */     if (clickAction && this.utilityItemsListener.blocksShooting(player) && isShootingWeaponInUse(player, event.getItem())) {
/* 254 */       event.setCancelled(true);
/* 255 */       event.setUseItemInHand(Event.Result.DENY);
/* 256 */       event.setUseInteractedBlock(Event.Result.DENY);
/* 257 */       player.sendActionBar(AtlantisActionBar.notice("Non puoi sparare dentro un fumogeno", NamedTextColor.RED));
/* 258 */       MainPm12Patch.cancelAutomaticFire(player.getUniqueId());
/*     */       
/*     */       return;
/*     */     } 
/* 262 */     if ((event.getAction() == Action.RIGHT_CLICK_AIR || event
/* 263 */       .getAction() == Action.RIGHT_CLICK_BLOCK) && 
/* 264 */       isMissingMagazineRightClick(player, event.getHand(), event.getItem())) {
/* 265 */       event.setUseItemInHand(Event.Result.DENY);
/*     */     }
/*     */     
/* 268 */     if (event.getHand() == EquipmentSlot.HAND && (event
/* 269 */       .getAction() == Action.LEFT_CLICK_AIR || event
/* 270 */       .getAction() == Action.LEFT_CLICK_BLOCK) && this.additionalItems
/* 271 */       .isType(player.getInventory().getItemInMainHand(), "mirino") && this.additionalItems
/* 272 */       .isFirearm(player.getInventory().getItemInOffHand())) {
/* 273 */       this.smanettaCommand.markOfficerAction(player);
/*     */     }
/*     */     
/* 276 */     if (event.getHand() == EquipmentSlot.HAND && event
/* 277 */       .getAction() != Action.PHYSICAL) {
/* 278 */       ItemStack item = event.getItem();
/*     */       
/* 280 */       boolean aimingWithTaser = (player.isSneaking() && this.additionalItems.isType(player.getInventory().getItemInOffHand(), "taser"));
/* 281 */       if (this.additionalItems.isType(item, "taser") || this.additionalItems.isType(item, "fumogeno") || this.additionalItems
/* 282 */         .isType(item, "visore") || aimingWithTaser) {
/* 283 */         event.setCancelled(true);
/* 284 */         event.setUseItemInHand(Event.Result.DENY);
/* 285 */         event.setUseInteractedBlock(Event.Result.DENY);
/*     */         return;
/*     */       } 
/*     */     } 
/* 289 */     super.onInteract(event);
/*     */   }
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
/*     */   @EventHandler(priority = EventPriority.HIGHEST)
/*     */   public void onDamage(EntityDamageByEntityEvent event) {
/*     */     // Byte code:
/*     */     //   0: aload_1
/*     */     //   1: invokevirtual getDamager : ()Lorg/bukkit/entity/Entity;
/*     */     //   4: astore #6
/*     */     //   6: aload #6
/*     */     //   8: instanceof org/bukkit/entity/Player
/*     */     //   11: ifeq -> 26
/*     */     //   14: aload #6
/*     */     //   16: checkcast org/bukkit/entity/Player
/*     */     //   19: astore #5
/*     */     //   21: aload #5
/*     */     //   23: goto -> 75
/*     */     //   26: aload_1
/*     */     //   27: invokevirtual getDamager : ()Lorg/bukkit/entity/Entity;
/*     */     //   30: astore #6
/*     */     //   32: aload #6
/*     */     //   34: instanceof org/bukkit/entity/Projectile
/*     */     //   37: ifeq -> 74
/*     */     //   40: aload #6
/*     */     //   42: checkcast org/bukkit/entity/Projectile
/*     */     //   45: astore #4
/*     */     //   47: aload #4
/*     */     //   49: invokeinterface getShooter : ()Lorg/bukkit/projectiles/ProjectileSource;
/*     */     //   54: astore #6
/*     */     //   56: aload #6
/*     */     //   58: instanceof org/bukkit/entity/Player
/*     */     //   61: ifeq -> 74
/*     */     //   64: aload #6
/*     */     //   66: checkcast org/bukkit/entity/Player
/*     */     //   69: astore_3
/*     */     //   70: aload_3
/*     */     //   71: goto -> 75
/*     */     //   74: aconst_null
/*     */     //   75: astore_2
/*     */     //   76: aload_2
/*     */     //   77: ifnull -> 149
/*     */     //   80: aload_1
/*     */     //   81: invokevirtual getDamager : ()Lorg/bukkit/entity/Entity;
/*     */     //   84: aload_2
/*     */     //   85: if_acmpne -> 149
/*     */     //   88: aload_0
/*     */     //   89: aload_2
/*     */     //   90: bipush #25
/*     */     //   92: invokevirtual isGunType : (Lorg/bukkit/entity/Player;I)Z
/*     */     //   95: ifeq -> 109
/*     */     //   98: aload_0
/*     */     //   99: aload_1
/*     */     //   100: invokevirtual getEntity : ()Lorg/bukkit/entity/Entity;
/*     */     //   103: invokevirtual pm12EffectiveDamage : (Lorg/bukkit/entity/Entity;)D
/*     */     //   106: goto -> 130
/*     */     //   109: aload_0
/*     */     //   110: aload_2
/*     */     //   111: iconst_2
/*     */     //   112: invokevirtual isGunType : (Lorg/bukkit/entity/Player;I)Z
/*     */     //   115: ifeq -> 129
/*     */     //   118: aload_0
/*     */     //   119: aload_1
/*     */     //   120: invokevirtual getEntity : ()Lorg/bukkit/entity/Entity;
/*     */     //   123: invokevirtual barrettEffectiveDamage : (Lorg/bukkit/entity/Entity;)D
/*     */     //   126: goto -> 130
/*     */     //   129: dconst_0
/*     */     //   130: dstore_3
/*     */     //   131: dload_3
/*     */     //   132: dconst_0
/*     */     //   133: dcmpl
/*     */     //   134: ifle -> 149
/*     */     //   137: aload_1
/*     */     //   138: aload_1
/*     */     //   139: invokevirtual getEntity : ()Lorg/bukkit/entity/Entity;
/*     */     //   142: dload_3
/*     */     //   143: invokestatic rawDamageForEffectiveDamage : (Lorg/bukkit/entity/Entity;D)D
/*     */     //   146: invokevirtual setDamage : (D)V
/*     */     //   149: aload_2
/*     */     //   150: ifnull -> 173
/*     */     //   153: aload_2
/*     */     //   154: invokestatic isTasered : (Lorg/bukkit/entity/Player;)Z
/*     */     //   157: ifne -> 167
/*     */     //   160: aload_2
/*     */     //   161: invokestatic isRestrained : (Lorg/bukkit/entity/Player;)Z
/*     */     //   164: ifeq -> 173
/*     */     //   167: aload_1
/*     */     //   168: iconst_1
/*     */     //   169: invokevirtual setCancelled : (Z)V
/*     */     //   172: return
/*     */     //   173: aload_2
/*     */     //   174: ifnull -> 218
/*     */     //   177: aload_0
/*     */     //   178: getfield utilityItemsListener : Lorg/example/UtilityItemsListener;
/*     */     //   181: aload_2
/*     */     //   182: invokevirtual blocksShooting : (Lorg/bukkit/entity/Player;)Z
/*     */     //   185: ifeq -> 218
/*     */     //   188: aload_1
/*     */     //   189: iconst_1
/*     */     //   190: invokevirtual setCancelled : (Z)V
/*     */     //   193: aload_2
/*     */     //   194: ldc_w 'Non puoi sparare dentro un fumogeno'
/*     */     //   197: getstatic net/kyori/adventure/text/format/NamedTextColor.RED : Lnet/kyori/adventure/text/format/NamedTextColor;
/*     */     //   200: invokestatic notice : (Ljava/lang/String;Lnet/kyori/adventure/text/format/NamedTextColor;)Lnet/kyori/adventure/text/Component;
/*     */     //   203: invokeinterface sendActionBar : (Lnet/kyori/adventure/text/Component;)V
/*     */     //   208: aload_2
/*     */     //   209: invokeinterface getUniqueId : ()Ljava/util/UUID;
/*     */     //   214: invokestatic cancelAutomaticFire : (Ljava/util/UUID;)V
/*     */     //   217: return
/*     */     //   218: aload_0
/*     */     //   219: aload_1
/*     */     //   220: invokespecial onDamage : (Lorg/bukkit/event/entity/EntityDamageByEntityEvent;)V
/*     */     //   223: return
/*     */     // Line number table:
/*     */     //   Java source line number -> byte code offset
/*     */     //   #295	-> 0
/*     */     //   #296	-> 26
/*     */     //   #297	-> 47
/*     */     //   #298	-> 76
/*     */     //   #299	-> 88
/*     */     //   #300	-> 109
/*     */     //   #301	-> 131
/*     */     //   #302	-> 137
/*     */     //   #305	-> 149
/*     */     //   #306	-> 167
/*     */     //   #307	-> 172
/*     */     //   #309	-> 173
/*     */     //   #310	-> 188
/*     */     //   #311	-> 193
/*     */     //   #313	-> 208
/*     */     //   #314	-> 217
/*     */     //   #316	-> 218
/*     */     //   #317	-> 223
/*     */     // Local variable table:
/*     */     //   start	length	slot	name	descriptor
/*     */     //   21	5	5	player	Lorg/bukkit/entity/Player;
/*     */     //   70	4	3	shooter	Lorg/bukkit/entity/Player;
/*     */     //   47	27	4	projectile	Lorg/bukkit/entity/Projectile;
/*     */     //   131	18	3	desiredDamage	D
/*     */     //   0	224	0	this	Lorg/example/ArmiAtlPlugin;
/*     */     //   0	224	1	event	Lorg/bukkit/event/entity/EntityDamageByEntityEvent;
/*     */     //   76	148	2	attacker	Lorg/bukkit/entity/Player;
/*     */   }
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
/*     */   private boolean isGunType(Player player, int type) {
/* 320 */     return (isGunType(player.getInventory().getItemInMainHand(), type) || 
/* 321 */       isGunType(player.getInventory().getItemInOffHand(), type));
/*     */   }
/*     */   
/*     */   private boolean isGunType(ItemStack item, int type) {
/* 325 */     return (item != null && item.getType() == Material.CROSSBOW && item.hasItemMeta() && ((Integer)item
/* 326 */       .getItemMeta().getPersistentDataContainer()
/* 327 */       .getOrDefault(this.gunTypeKey, PersistentDataType.INTEGER, Integer.valueOf(0))).intValue() == type);
/*     */   }
/*     */   private double pm12EffectiveDamage(Entity target) {
/*     */     LivingEntity livingTarget;
/* 331 */     if (target instanceof LivingEntity) { livingTarget = (LivingEntity)target; }
/* 332 */     else { return 0.0D; }
/*     */     
/* 334 */     EntityEquipment equipment = livingTarget.getEquipment();
/* 335 */     if (equipment == null) {
/* 336 */       return 6.0D;
/*     */     }
/*     */     
/* 339 */     ItemStack chestplate = equipment.getChestplate();
/* 340 */     if (chestplate != null && chestplate.getType() == Material.DIAMOND_CHESTPLATE) {
/* 341 */       return 4.0D;
/*     */     }
/* 343 */     if (chestplate != null && chestplate.getType() == Material.GOLDEN_CHESTPLATE) {
/* 344 */       return 5.0D;
/*     */     }
/* 346 */     for (ItemStack armorPiece : equipment.getArmorContents()) {
/* 347 */       if (armorPiece != null && !armorPiece.getType().isAir()) {
/* 348 */         return 0.0D;
/*     */       }
/*     */     } 
/* 351 */     return 6.0D;
/*     */   }
/*     */   private double barrettEffectiveDamage(Entity target) {
/*     */     LivingEntity livingTarget;
/* 355 */     if (target instanceof LivingEntity) { livingTarget = (LivingEntity)target; }
/* 356 */     else { return 0.0D; }
/*     */     
/* 358 */     EntityEquipment equipment = livingTarget.getEquipment();
/* 359 */     ItemStack chestplate = (equipment == null) ? null : equipment.getChestplate();
/* 360 */     return (chestplate != null && chestplate.getType() == Material.DIAMOND_CHESTPLATE) ? 
/* 361 */       18.0D : livingTarget.getHealth();
/*     */   }
/*     */   static double rawDamageForEffectiveDamage(Entity target, double desiredDamage) {
/*     */     LivingEntity livingTarget;
/* 365 */     if (target instanceof LivingEntity) { livingTarget = (LivingEntity)target; }
/* 366 */     else { return desiredDamage; }
/*     */ 
/*     */     
/* 369 */     double armor = (livingTarget.getAttribute(Attribute.GENERIC_ARMOR) == null) ? 0.0D : livingTarget.getAttribute(Attribute.GENERIC_ARMOR).getValue();
/*     */     
/* 371 */     double toughness = (livingTarget.getAttribute(Attribute.GENERIC_ARMOR_TOUGHNESS) == null) ? 0.0D : livingTarget.getAttribute(Attribute.GENERIC_ARMOR_TOUGHNESS).getValue();
/* 372 */     double low = desiredDamage;
/* 373 */     double high = desiredDamage;
/* 374 */     while (damageAfterArmor(high, armor, toughness) < desiredDamage) {
/* 375 */       high *= 2.0D;
/*     */     }
/* 377 */     for (int i = 0; i < 32; i++) {
/* 378 */       double middle = (low + high) / 2.0D;
/* 379 */       if (damageAfterArmor(middle, armor, toughness) < desiredDamage) {
/* 380 */         low = middle;
/*     */       } else {
/* 382 */         high = middle;
/*     */       } 
/*     */     } 
/* 385 */     return high;
/*     */   }
/*     */   
/*     */   private static double damageAfterArmor(double damage, double armor, double toughness) {
/* 389 */     double reduction = Math.min(20.0D, Math.max(armor / 5.0D, armor - damage / (2.0D + toughness / 4.0D)));
/* 390 */     return damage * (1.0D - reduction / 25.0D);
/*     */   }
/*     */   
/*     */   private boolean isShootingWeaponInUse(Player player, ItemStack clickedItem) {
/* 394 */     ItemStack mainHand = player.getInventory().getItemInMainHand();
/* 395 */     ItemStack offHand = player.getInventory().getItemInOffHand();
/* 396 */     return (isShootingWeapon(clickedItem) || 
/* 397 */       isShootingWeapon(mainHand) || (this.additionalItems
/* 398 */       .isType(clickedItem, "mirino") && 
/* 399 */       isShootingWeapon(offHand)) || (player
/* 400 */       .isSneaking() && this.additionalItems.isType(offHand, "taser")));
/*     */   }
/*     */   
/*     */   private boolean isShootingWeapon(ItemStack item) {
/* 404 */     return (this.additionalItems.isFirearm(item) || this.additionalItems.isType(item, "taser"));
/*     */   }
/*     */ 
/*     */   
/*     */   private boolean isMissingMagazineRightClick(Player player, EquipmentSlot hand, ItemStack clickedItem) {
/* 409 */     ItemStack firearm, mainHand = player.getInventory().getItemInMainHand();
/* 410 */     ItemStack offHand = player.getInventory().getItemInOffHand();
/* 411 */     if (AdditionalItemFactory.isMagazine(mainHand) || AdditionalItemFactory.isMagazine(offHand)) {
/* 412 */       return false;
/*     */     }
/*     */ 
/*     */     
/* 416 */     if (this.additionalItems.isFirearm(clickedItem)) {
/* 417 */       firearm = clickedItem;
/* 418 */     } else if (hand == EquipmentSlot.HAND && this.additionalItems.isFirearm(mainHand)) {
/* 419 */       firearm = mainHand;
/* 420 */     } else if (hand == EquipmentSlot.HAND && (this.additionalItems
/* 421 */       .isType(clickedItem, "mirino") || this.additionalItems
/* 422 */       .isType(mainHand, "mirino")) && this.additionalItems
/* 423 */       .isFirearm(offHand)) {
/* 424 */       firearm = offHand;
/* 425 */     } else if (hand == EquipmentSlot.OFF_HAND && this.additionalItems.isFirearm(offHand)) {
/* 426 */       firearm = offHand;
/*     */     } else {
/* 428 */       firearm = null;
/*     */     } 
/* 430 */     if (firearm == null) {
/* 431 */       return false;
/*     */     }
/*     */     
/* 434 */     return (!firearm.hasItemMeta() || ((Integer)firearm
/* 435 */       .getItemMeta().getPersistentDataContainer()
/* 436 */       .getOrDefault(this.hasMagazineKey, PersistentDataType.INTEGER, Integer.valueOf(0))).intValue() != 1);
/*     */   }
/*     */   private boolean openMeleeWeapons(CommandSender sender, Command command, String label, String[] args) {
/*     */     Player player;
/* 440 */     if (sender instanceof Player) { player = (Player)sender; }
/* 441 */     else { sender.sendMessage("Questo comando può essere usato solo da un giocatore.");
/* 442 */       return true; }
/*     */ 
/*     */     
/* 445 */     this.meleeWeaponListener.openMenu(player);
/* 446 */     return true;
/*     */   }
/*     */   
/*     */   private void giveItem(Player player, ItemStack item) {
/* 450 */     player.getInventory().addItem(new ItemStack[] { item }).values()
/* 451 */       .forEach(leftover -> player.getWorld().dropItemNaturally(player.getLocation(), leftover));
/*     */   }
/*     */ }


/* Location:              C:\Users\signo\Downloads\0-ArmiAtl.jar!\org\example\ArmiAtlPlugin.class
 * Java compiler version: 21 (65.0)
 * JD-Core Version:       1.1.3
 */