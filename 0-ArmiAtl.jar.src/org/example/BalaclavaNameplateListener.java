/*     */ package org.example;
/*     */ import java.lang.reflect.Method;
/*     */ import java.util.HashMap;
/*     */ import java.util.HashSet;
/*     */ import java.util.Map;
/*     */ import java.util.Set;
/*     */ import java.util.UUID;
/*     */ import java.util.concurrent.ConcurrentHashMap;
/*     */ import java.util.logging.Level;
/*     */ import net.kyori.adventure.text.Component;
/*     */ import net.kyori.adventure.text.format.NamedTextColor;
/*     */ import net.kyori.adventure.text.format.TextColor;
/*     */ import org.bukkit.Bukkit;
/*     */ import org.bukkit.entity.Display;
/*     */ import org.bukkit.entity.Entity;
/*     */ import org.bukkit.entity.HumanEntity;
/*     */ import org.bukkit.entity.Player;
/*     */ import org.bukkit.entity.TextDisplay;
/*     */ import org.bukkit.event.EventHandler;
/*     */ import org.bukkit.event.EventPriority;
/*     */ import org.bukkit.event.Listener;
/*     */ import org.bukkit.event.inventory.InventoryClickEvent;
/*     */ import org.bukkit.event.inventory.InventoryDragEvent;
/*     */ import org.bukkit.event.player.PlayerJoinEvent;
/*     */ import org.bukkit.event.player.PlayerQuitEvent;
/*     */ import org.bukkit.inventory.ItemStack;
/*     */ import org.bukkit.plugin.Plugin;
/*     */ import org.bukkit.scheduler.BukkitTask;
/*     */ import org.bukkit.scoreboard.Scoreboard;
/*     */ import org.bukkit.scoreboard.Team;
/*     */ import org.bukkit.util.Transformation;
/*     */ import org.joml.AxisAngle4f;
/*     */ import org.joml.Vector3f;
/*     */ 
/*     */ final class BalaclavaNameplateListener implements Listener {
/*     */   private final Plugin plugin;
/*  37 */   private final Map<UUID, TextDisplay> nameplates = new ConcurrentHashMap<>(); private final AdditionalItemFactory items;
/*  38 */   private final Map<UUID, Map<Scoreboard, String>> previousTeams = new HashMap<>();
/*  39 */   private final Map<UUID, Component> previousDisplayNames = new HashMap<>();
/*  40 */   private final Map<UUID, String> maskedNames = new HashMap<>();
/*     */   private final BukkitTask syncTask;
/*     */   private boolean tabApiWarningLogged;
/*     */   
/*     */   BalaclavaNameplateListener(Plugin plugin, AdditionalItemFactory items) {
/*  45 */     this.plugin = plugin;
/*  46 */     this.items = items;
/*  47 */     this.syncTask = Bukkit.getScheduler().runTaskTimer(plugin, this::updateOnlinePlayers, 1L, 10L);
/*     */   }
/*     */   
/*     */   void shutdown() {
/*  51 */     this.syncTask.cancel();
/*  52 */     this.nameplates.values().forEach(Entity::remove);
/*  53 */     this.nameplates.clear();
/*  54 */     for (UUID playerId : new HashSet(this.previousTeams.keySet())) {
/*  55 */       restoreNameTag(playerId);
/*     */     }
/*     */   }
/*     */   
/*     */   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
/*     */   public void onInventoryClick(InventoryClickEvent event) {
/*  61 */     HumanEntity humanEntity = event.getWhoClicked(); if (humanEntity instanceof Player) { Player player = (Player)humanEntity;
/*  62 */       Bukkit.getScheduler().runTask(this.plugin, () -> updatePlayer(player)); }
/*     */   
/*     */   }
/*     */   
/*     */   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
/*     */   public void onInventoryDrag(InventoryDragEvent event) {
/*  68 */     HumanEntity humanEntity = event.getWhoClicked(); if (humanEntity instanceof Player) { Player player = (Player)humanEntity;
/*  69 */       Bukkit.getScheduler().runTask(this.plugin, () -> updatePlayer(player)); }
/*     */   
/*     */   }
/*     */   
/*     */   @EventHandler(priority = EventPriority.MONITOR)
/*     */   public void onJoin(PlayerJoinEvent event) {
/*  75 */     Bukkit.getScheduler().runTask(this.plugin, () -> updatePlayer(event.getPlayer()));
/*     */   }
/*     */   
/*     */   @EventHandler(priority = EventPriority.MONITOR)
/*     */   public void onQuit(PlayerQuitEvent event) {
/*  80 */     removeNameplate(event.getPlayer().getUniqueId());
/*     */   }
/*     */   
/*     */   private void updateOnlinePlayers() {
/*  84 */     for (Player player : Bukkit.getOnlinePlayers()) {
/*  85 */       updatePlayer(player);
/*     */     }
/*     */   }
/*     */   
/*     */   private void updatePlayer(Player player) {
/*  90 */     UUID playerId = player.getUniqueId();
/*  91 */     ItemStack helmet = player.getInventory().getHelmet();
/*  92 */     if (this.items.isType(helmet, "passamontagna")) {
/*  93 */       hideNameTag(player);
/*  94 */       TextDisplay display = this.nameplates.get(playerId);
/*  95 */       if (display == null || !display.isValid() || !player.getPassengers().contains(display)) {
/*  96 */         removeNameplate(playerId);
/*  97 */         display = (TextDisplay)player.getWorld().spawn(player.getLocation(), TextDisplay.class, entity -> {
/*     */               entity.text((Component)Component.text("Anonimo", (TextColor)NamedTextColor.WHITE));
/*     */               
/*     */               entity.setBillboard(Display.Billboard.CENTER);
/*     */               entity.setPersistent(false);
/*     */               entity.setTransformation(new Transformation(new Vector3f(0.0F, 0.4F, 0.0F), new AxisAngle4f(), new Vector3f(1.0F, 1.0F, 1.0F), new AxisAngle4f()));
/*     */             });
/* 104 */         player.addPassenger((Entity)display);
/* 105 */         player.hideEntity(this.plugin, (Entity)display);
/* 106 */         this.nameplates.put(playerId, display);
/*     */       } 
/*     */     } else {
/* 109 */       removeNameplate(playerId);
/* 110 */       restoreNameTag(playerId);
/*     */     } 
/*     */   }
/*     */   
/*     */   private void hideNameTag(Player player) {
/* 115 */     UUID playerId = player.getUniqueId();
/* 116 */     this.maskedNames.put(playerId, player.getName());
/* 117 */     Map<Scoreboard, String> original = this.previousTeams.computeIfAbsent(playerId, ignored -> new HashMap<>());
/* 118 */     Set<Scoreboard> scoreboards = new HashSet<>();
/* 119 */     scoreboards.add(Bukkit.getScoreboardManager().getMainScoreboard());
/* 120 */     for (Player viewer : Bukkit.getOnlinePlayers()) {
/* 121 */       scoreboards.add(viewer.getScoreboard());
/*     */     }
/*     */     
/* 124 */     for (Scoreboard scoreboard : scoreboards) {
/* 125 */       Team anonymous = scoreboard.getTeam("armiatl_anon");
/* 126 */       if (anonymous == null) {
/* 127 */         anonymous = scoreboard.registerNewTeam("armiatl_anon");
/*     */       }
/* 129 */       anonymous.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.NEVER);
/* 130 */       Team current = scoreboard.getEntryTeam(player.getName());
/* 131 */       if (current != anonymous) {
/* 132 */         if (!original.containsKey(scoreboard)) {
/* 133 */           original.put(scoreboard, (current == null) ? null : current.getName());
/*     */         }
/* 135 */         if (current != null) {
/* 136 */           current.removeEntry(player.getName());
/*     */         }
/* 138 */         anonymous.addEntry(player.getName());
/*     */       } 
/*     */     } 
/* 141 */     this.previousDisplayNames.putIfAbsent(playerId, player.displayName());
/* 142 */     player.displayName((Component)Component.text("Anonimo", (TextColor)NamedTextColor.WHITE));
/* 143 */     setTabNameTagVisibility(player, false);
/*     */   }
/*     */   
/*     */   private void restoreNameTag(UUID playerId) {
/* 147 */     Map<Scoreboard, String> original = this.previousTeams.remove(playerId);
/* 148 */     Player player = Bukkit.getPlayer(playerId);
/* 149 */     String playerName = (player == null) ? this.maskedNames.remove(playerId) : player.getName();
/* 150 */     if (playerName == null) {
/*     */       return;
/*     */     }
/* 153 */     this.maskedNames.remove(playerId);
/* 154 */     Component previousDisplayName = this.previousDisplayNames.remove(playerId);
/* 155 */     if (player != null) {
/* 156 */       if (previousDisplayName != null) {
/* 157 */         player.displayName(previousDisplayName);
/*     */       }
/* 159 */       setTabNameTagVisibility(player, true);
/*     */     } 
/* 161 */     Set<Scoreboard> scoreboards = new HashSet<>();
/* 162 */     scoreboards.add(Bukkit.getScoreboardManager().getMainScoreboard());
/* 163 */     for (Player viewer : Bukkit.getOnlinePlayers()) {
/* 164 */       scoreboards.add(viewer.getScoreboard());
/*     */     }
/* 166 */     if (original != null) {
/* 167 */       scoreboards.addAll(original.keySet());
/*     */     }
/*     */     
/* 170 */     for (Scoreboard scoreboard : scoreboards) {
/* 171 */       Team anonymous = scoreboard.getTeam("armiatl_anon");
/* 172 */       if (anonymous != null) {
/* 173 */         anonymous.removeEntry(playerName);
/*     */       }
/* 175 */       String previousTeamName = (original == null) ? null : original.get(scoreboard);
/*     */       
/* 177 */       Team previous = (previousTeamName == null || previousTeamName.equals("armiatl_anon")) ? null : scoreboard.getTeam(previousTeamName);
/* 178 */       if (previous != null) {
/* 179 */         previous.addEntry(playerName);
/*     */       }
/*     */     } 
/*     */   }
/*     */   
/*     */   private void setTabNameTagVisibility(Player player, boolean visible) {
/* 185 */     Plugin tabPlugin = Bukkit.getPluginManager().getPlugin("TAB");
/* 186 */     if (tabPlugin == null || !tabPlugin.isEnabled()) {
/*     */       return;
/*     */     }
/*     */     
/*     */     try {
/* 191 */       ClassLoader classLoader = tabPlugin.getClass().getClassLoader();
/* 192 */       Class<?> tabApiClass = classLoader.loadClass("me.neznamy.tab.api.TabAPI");
/* 193 */       Object tabApi = tabApiClass.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
/* 194 */       Object tabPlayer = getTabPlayer(tabApiClass, tabApi, player);
/* 195 */       if (tabPlayer == null) {
/* 196 */         throw new ReflectiveOperationException("TAB did not return a player for " + player.getName());
/*     */       }
/*     */       
/* 199 */       Object nameTagManager = tabApiClass.getMethod("getNameTagManager", new Class[0]).invoke(tabApi, new Object[0]);
/* 200 */       Class<?> managerClass = classLoader.loadClass("me.neznamy.tab.api.nametag.NameTagManager");
/* 201 */       Class<?> tabPlayerClass = classLoader.loadClass("me.neznamy.tab.api.TabPlayer");
/* 202 */       String methodName = visible ? "showNameTag" : "hideNameTag";
/* 203 */       Method method = managerClass.getMethod(methodName, new Class[] { tabPlayerClass });
/* 204 */       method.invoke(nameTagManager, new Object[] { tabPlayer });
/* 205 */     } catch (ReflectiveOperationException|LinkageError exception) {
/* 206 */       if (!this.tabApiWarningLogged) {
/* 207 */         this.plugin.getLogger().log(Level.WARNING, "Unable to update nametag visibility through TAB.", exception);
/* 208 */         this.tabApiWarningLogged = true;
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   private Object getTabPlayer(Class<?> tabApiClass, Object tabApi, Player player) throws ReflectiveOperationException {
/* 215 */     Class<?>[] parameterTypes = new Class[] { UUID.class, Player.class, String.class };
/* 216 */     Object[] identifiers = { player.getUniqueId(), player, player.getName() };
/* 217 */     for (int i = 0; i < parameterTypes.length; i++) {
/*     */       
/*     */       try {
/* 220 */         Object tabPlayer = tabApiClass.getMethod("getPlayer", new Class[] { parameterTypes[i] }).invoke(tabApi, new Object[] { identifiers[i] });
/* 221 */         if (tabPlayer != null) {
/* 222 */           return tabPlayer;
/*     */         }
/* 224 */       } catch (NoSuchMethodException noSuchMethodException) {}
/*     */     } 
/*     */ 
/*     */     
/* 228 */     return null;
/*     */   }
/*     */   
/*     */   private void removeNameplate(UUID playerId) {
/* 232 */     TextDisplay display = this.nameplates.remove(playerId);
/* 233 */     if (display != null)
/* 234 */       display.remove(); 
/*     */   }
/*     */ }


/* Location:              C:\Users\signo\Downloads\0-ArmiAtl.jar!\org\example\BalaclavaNameplateListener.class
 * Java compiler version: 21 (65.0)
 * JD-Core Version:       1.1.3
 */