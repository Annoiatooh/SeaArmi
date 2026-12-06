/*     */ package org.example;
/*     */ 
/*     */ import java.util.List;
/*     */ import java.util.Set;
/*     */ import net.kyori.adventure.text.Component;
/*     */ import net.kyori.adventure.text.format.NamedTextColor;
/*     */ import net.kyori.adventure.text.format.TextColor;
/*     */ import net.kyori.adventure.text.format.TextDecoration;
/*     */ import org.bukkit.Material;
/*     */ import org.bukkit.NamespacedKey;
/*     */ import org.bukkit.inventory.ItemStack;
/*     */ import org.bukkit.inventory.meta.ItemMeta;
/*     */ import org.bukkit.persistence.PersistentDataContainer;
/*     */ import org.bukkit.persistence.PersistentDataType;
/*     */ import org.bukkit.plugin.Plugin;
/*     */ 
/*     */ final class AdditionalItemFactory {
/*  18 */   private static final Set<String> FIREARM_TYPES = Set.of((Object[])new String[] { "glock", "fs92", "px4", "mp5", "pm12", "pmx", "m4a1", "aug", "sc7090", "hk416", "arx200", "spas15", "barrett", "sako" });
/*     */   private static final int FIRST_MAGAZINE_MODEL_ID = 394;
/*     */   private static final int LAST_MAGAZINE_MODEL_ID = 396;
/*  21 */   private static final Set<Integer> ARMIATL_GUN_TYPES = Set.of(Integer.valueOf(2), Integer.valueOf(4), Integer.valueOf(5), Integer.valueOf(6), Integer.valueOf(8), Integer.valueOf(9), Integer.valueOf(17), Integer.valueOf(18), Integer.valueOf(24), Integer.valueOf(25));
/*     */   private final NamespacedKey typeKey;
/*     */   private final NamespacedKey gunTypeKey;
/*     */   private final NamespacedKey chargesKey;
/*     */   private final NamespacedKey usesKey;
/*     */   private final NamespacedKey balaclavaKey;
/*  27 */   private final NamespacedKey atlantisTypeKey = new NamespacedKey("atlantisweapons", "tipo");
/*  28 */   private final NamespacedKey atlantisChargesKey = new NamespacedKey("atlantisweapons", "taser_cariche");
/*  29 */   private final NamespacedKey atlantisLoadedKey = new NamespacedKey("atlantisweapons", "taser_caricato");
/*  30 */   private final NamespacedKey atlantisUsesKey = new NamespacedKey("atlantisweapons", "usi");
/*     */   
/*     */   AdditionalItemFactory(Plugin plugin) {
/*  33 */     this.typeKey = new NamespacedKey(plugin, "tipo_oggetto_extra");
/*  34 */     this.gunTypeKey = new NamespacedKey(plugin, "tipo_arma");
/*  35 */     this.chargesKey = new NamespacedKey(plugin, "cariche_taser");
/*  36 */     this.usesKey = new NamespacedKey(plugin, "usi_corda");
/*  37 */     this.balaclavaKey = new NamespacedKey(plugin, "passamontagna");
/*     */   }
/*     */   
/*     */   ItemStack createTaser() {
/*  41 */     return createTaser(4);
/*     */   }
/*     */   
/*     */   ItemStack createTaser(int charges) {
/*  45 */     ItemStack item = new ItemStack(Material.CROSSBOW);
/*  46 */     ItemMeta meta = item.getItemMeta();
/*  47 */     meta.displayName(displayName("Pistola elettrica"));
/*  48 */     meta.setCustomModelData(Integer.valueOf((charges > 0) ? 20 : 21));
/*  49 */     meta.setMaxStackSize(Integer.valueOf(1));
/*  50 */     tagType(meta, "taser");
/*  51 */     meta.getPersistentDataContainer().set(this.chargesKey, PersistentDataType.INTEGER, Integer.valueOf(charges));
/*  52 */     meta.getPersistentDataContainer().set(this.atlantisChargesKey, PersistentDataType.INTEGER, Integer.valueOf(charges));
/*  53 */     meta.getPersistentDataContainer().set(this.atlantisLoadedKey, PersistentDataType.BYTE, 
/*  54 */         Byte.valueOf((byte)((charges > 0) ? 1 : 0)));
/*  55 */     item.setItemMeta(meta);
/*  56 */     return item;
/*     */   }
/*     */   
/*     */   ItemStack createTaserDarts() {
/*  60 */     ItemStack item = createStick("Dardo Pistola elettrica", 398, "dardo_taser", 16);
/*  61 */     item.setAmount(16);
/*  62 */     return item;
/*     */   }
/*     */   
/*     */   ItemStack createSmokeGrenade() {
/*  66 */     return createStick("Fumogeno", 144, "fumogeno", 16);
/*     */   }
/*     */   
/*     */   ItemStack createNightVisionVisor() {
/*  70 */     return createStick("Visore Notturno", 290, "visore", 1);
/*     */   }
/*     */   
/*     */   ItemStack createHandcuffs() {
/*  74 */     return createStick("Manette", 68, "manette", 1);
/*     */   }
/*     */   
/*     */   ItemStack createTronchesi() {
/*  78 */     return createTronchesi(10);
/*     */   }
/*     */   
/*     */   ItemStack createTronchesi(int uses) {
/*  82 */     return createItemWithUses("Tronchesi", 291, "tronchesi", uses);
/*     */   }
/*     */   
/*     */   ItemStack createBalaclava() {
/*  86 */     ItemStack item = createStick("Passamontagna", 64, "passamontagna", 1);
/*  87 */     ItemMeta meta = item.getItemMeta();
/*  88 */     meta.getPersistentDataContainer().set(this.balaclavaKey, PersistentDataType.BYTE, Byte.valueOf((byte)1));
/*  89 */     item.setItemMeta(meta);
/*  90 */     return item;
/*     */   }
/*     */   
/*     */   ItemStack createRope() {
/*  94 */     return createRope(10);
/*     */   }
/*     */   
/*     */   ItemStack createRope(int uses) {
/*  98 */     return createItemWithUses("Corda", 142, "corda", uses);
/*     */   }
/*     */   
/*     */   private ItemStack createItemWithUses(String name, int customModelData, String type, int uses) {
/* 102 */     ItemStack item = createStick(name, customModelData, type, 1);
/* 103 */     ItemMeta meta = item.getItemMeta();
/* 104 */     meta.getPersistentDataContainer().set(this.usesKey, PersistentDataType.INTEGER, Integer.valueOf(uses));
/* 105 */     meta.getPersistentDataContainer().set(this.atlantisUsesKey, PersistentDataType.INTEGER, Integer.valueOf(uses));
/* 106 */     meta.lore(List.of(Component.text("Utilizzi: " + uses, (TextColor)NamedTextColor.GRAY)
/* 107 */           .decoration(TextDecoration.ITALIC, false)));
/* 108 */     item.setItemMeta(meta);
/* 109 */     return item;
/*     */   }
/*     */   
/*     */   boolean isType(ItemStack item, String type) {
/* 113 */     if (item == null || !item.hasItemMeta()) {
/* 114 */       return false;
/*     */     }
/* 116 */     String localType = (String)item.getItemMeta().getPersistentDataContainer().get(this.typeKey, PersistentDataType.STRING);
/*     */     
/* 118 */     String atlantisType = (String)item.getItemMeta().getPersistentDataContainer().get(this.atlantisTypeKey, PersistentDataType.STRING);
/* 119 */     return (type.equals(localType) || type.equals(atlantisType));
/*     */   }
/*     */   
/*     */   boolean isFirearm(ItemStack item) {
/* 123 */     if (item == null || !item.hasItemMeta()) {
/* 124 */       return false;
/*     */     }
/* 126 */     PersistentDataContainer data = item.getItemMeta().getPersistentDataContainer();
/* 127 */     String type = (String)data.get(this.atlantisTypeKey, PersistentDataType.STRING);
/* 128 */     Integer gunType = (Integer)data.get(this.gunTypeKey, PersistentDataType.INTEGER);
/* 129 */     return ((type != null && FIREARM_TYPES.contains(type)) || (gunType != null && ARMIATL_GUN_TYPES
/* 130 */       .contains(gunType)));
/*     */   }
/*     */   
/*     */   static boolean isMagazine(ItemStack item) {
/* 134 */     if (item == null || item.getType() != Material.STICK || !item.hasItemMeta() || 
/* 135 */       !item.getItemMeta().hasCustomModelData()) {
/* 136 */       return false;
/*     */     }
/* 138 */     int model = item.getItemMeta().getCustomModelData();
/* 139 */     return (model >= 394 && model <= 396);
/*     */   }
/*     */   
/*     */   int charges(ItemStack item) {
/* 143 */     if (item == null || !item.hasItemMeta()) {
/* 144 */       return 0;
/*     */     }
/* 146 */     return ((Integer)item.getItemMeta().getPersistentDataContainer()
/* 147 */       .getOrDefault(this.chargesKey, PersistentDataType.INTEGER, item
/* 148 */         .getItemMeta().getPersistentDataContainer()
/* 149 */         .getOrDefault(this.atlantisChargesKey, PersistentDataType.INTEGER, Integer.valueOf(0)))).intValue();
/*     */   }
/*     */   
/*     */   int ropeUses(ItemStack item) {
/* 153 */     return uses(item);
/*     */   }
/*     */   
/*     */   int uses(ItemStack item) {
/* 157 */     if (item == null || !item.hasItemMeta()) {
/* 158 */       return 0;
/*     */     }
/* 160 */     return ((Integer)item.getItemMeta().getPersistentDataContainer()
/* 161 */       .getOrDefault(this.usesKey, PersistentDataType.INTEGER, item
/* 162 */         .getItemMeta().getPersistentDataContainer()
/* 163 */         .getOrDefault(this.atlantisUsesKey, PersistentDataType.INTEGER, Integer.valueOf(0)))).intValue();
/*     */   }
/*     */   
/*     */   ItemStack createRopeAfterUse(int uses) {
/* 167 */     return (uses > 0) ? createRope(uses) : new ItemStack(Material.AIR);
/*     */   }
/*     */   
/*     */   private ItemStack createStick(String name, int customModelData, String type, int maxStackSize) {
/* 171 */     ItemStack item = new ItemStack(Material.STICK);
/* 172 */     ItemMeta meta = item.getItemMeta();
/* 173 */     meta.displayName(displayName(name));
/* 174 */     meta.setCustomModelData(Integer.valueOf(customModelData));
/* 175 */     meta.setMaxStackSize(Integer.valueOf(maxStackSize));
/* 176 */     tagType(meta, type);
/* 177 */     item.setItemMeta(meta);
/* 178 */     return item;
/*     */   }
/*     */   
/*     */   void tagType(ItemMeta meta, String type) {
/* 182 */     meta.getPersistentDataContainer().set(this.typeKey, PersistentDataType.STRING, type);
/* 183 */     meta.getPersistentDataContainer().set(this.atlantisTypeKey, PersistentDataType.STRING, type);
/*     */   }
/*     */   
/*     */   private Component displayName(String name) {
/* 187 */     return Component.text(name, (TextColor)NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false);
/*     */   }
/*     */ }


/* Location:              C:\Users\signo\Downloads\0-ArmiAtl.jar!\org\example\AdditionalItemFactory.class
 * Java compiler version: 21 (65.0)
 * JD-Core Version:       1.1.3
 */