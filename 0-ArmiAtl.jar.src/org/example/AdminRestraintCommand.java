/*    */ package org.example;
/*    */ 
/*    */ import net.kyori.adventure.text.Component;
/*    */ import net.kyori.adventure.text.format.NamedTextColor;
/*    */ import net.kyori.adventure.text.format.TextColor;
/*    */ import org.bukkit.Bukkit;
/*    */ import org.bukkit.command.Command;
/*    */ import org.bukkit.command.CommandExecutor;
/*    */ import org.bukkit.command.CommandSender;
/*    */ import org.bukkit.entity.Player;
/*    */ 
/*    */ final class AdminRestraintCommand implements CommandExecutor {
/*    */   private static final String PERMISSION = "atlantisweapons.admin";
/*    */   
/*    */   AdminRestraintCommand(UtilityItemsListener utilityItems) {
/* 16 */     this.utilityItems = utilityItems;
/*    */   }
/*    */   private final UtilityItemsListener utilityItems;
/*    */   
/*    */   public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
/* 21 */     if (!sender.isOp() && !sender.hasPermission("atlantisweapons.admin")) {
/* 22 */       sender.sendMessage((Component)Component.text("Non hai il permesso.", (TextColor)NamedTextColor.RED));
/* 23 */       return true;
/*    */     } 
/* 25 */     if (args.length != 1) {
/* 26 */       sender.sendMessage((Component)Component.text("Uso: /" + label + " (nick)", (TextColor)NamedTextColor.RED));
/* 27 */       return true;
/*    */     } 
/*    */     
/* 30 */     Player target = Bukkit.getPlayerExact(args[0]);
/* 31 */     if (target == null) {
/* 32 */       sender.sendMessage((Component)Component.text("Giocatore non trovato.", (TextColor)NamedTextColor.RED));
/* 33 */       return true;
/*    */     } 
/*    */     
/* 36 */     boolean ropeCommand = command.getName().equalsIgnoreCase("adminscorda");
/* 37 */     String restraintType = UtilityItemsListener.restraintType(target);
/* 38 */     if (!UtilityItemsListener.isRestrained(target)) {
/* 39 */       sender.sendMessage((Component)Component.text(target.getName() + " non è ammanettato né legato.", (TextColor)NamedTextColor.RED));
/*    */       
/* 41 */       return true;
/*    */     } 
/* 43 */     if (ropeCommand && !"corda".equals(restraintType)) {
/* 44 */       sender.sendMessage((Component)Component.text(target.getName() + " è ammanettato: usa /adminsmanetta.", (TextColor)NamedTextColor.RED));
/*    */       
/* 46 */       return true;
/*    */     } 
/* 48 */     if (!ropeCommand && !"manette".equals(restraintType)) {
/* 49 */       sender.sendMessage((Component)Component.text(target.getName() + " è legato con la corda: usa /adminscorda.", (TextColor)NamedTextColor.RED));
/*    */       
/* 51 */       return true;
/*    */     } 
/* 53 */     if (!this.utilityItems.releaseByStaff(target, restraintType)) {
/* 54 */       sender.sendMessage((Component)Component.text(target.getName() + " non è più immobilizzato.", (TextColor)NamedTextColor.RED));
/*    */       
/* 56 */       return true;
/*    */     } 
/*    */     
/* 59 */     sender.sendMessage((Component)Component.text("Hai liberato " + target.getName() + ".", (TextColor)NamedTextColor.GREEN));
/* 60 */     target.sendMessage((Component)Component.text(ropeCommand ? "Ti hanno slegato." : "Ti hanno tolto le manette.", (TextColor)NamedTextColor.GREEN));
/*    */     
/* 62 */     return true;
/*    */   }
/*    */ }


/* Location:              C:\Users\signo\Downloads\0-ArmiAtl.jar!\org\example\AdminRestraintCommand.class
 * Java compiler version: 21 (65.0)
 * JD-Core Version:       1.1.3
 */