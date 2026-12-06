/*    */ package org.example;
/*    */ import net.kyori.adventure.key.Key;
/*    */ import net.kyori.adventure.text.Component;
/*    */ import net.kyori.adventure.text.TextComponent;
/*    */ import net.kyori.adventure.text.format.NamedTextColor;
/*    */ import net.kyori.adventure.text.format.TextColor;
/*    */ 
/*    */ final class AtlantisActionBar {
/*  9 */   private static final Key BAR_FONT = Key.key("atlantis", "armi");
/* 10 */   private static final Key SPACE_FONT = Key.key("mythichud", "spaces");
/* 11 */   private static final Key MAGAZINE_FONT = Key.key("minecraft", "caricatore");
/* 12 */   private static final Key DEFAULT_FONT = Key.key("minecraft", "default");
/* 13 */   private static final char[] CENTER_GLYPHS = new char[] { '', '', '', '', '', '', '', '', '' };
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   static Component taser(int charges, int capacity) {
/* 21 */     TextComponent textComponent = Component.text("" + charges + "/" + charges, (TextColor)NamedTextColor.WHITE);
/* 22 */     return magazinePanel()
/* 23 */       .append(Component.text("Caricatore » ", (TextColor)NamedTextColor.GRAY).font(DEFAULT_FONT))
/* 24 */       .append(textComponent.font(DEFAULT_FONT));
/*    */   }
/*    */   
/*    */   static Component taserNotice(String message, NamedTextColor color) {
/* 28 */     return magazinePanel()
/* 29 */       .append(space("Nessun dardo".equals(message) ? 12 : -8))
/* 30 */       .append(Component.text(message, (TextColor)color).font(DEFAULT_FONT));
/*    */   }
/*    */   
/*    */   static Component notice(String message, NamedTextColor color) {
/* 34 */     int textWidth = message.length() * 5;
/* 35 */     int margin = Math.max(0, (230 - textWidth) / 2);
/* 36 */     Component background = Component.text(drawBackground(230), (TextColor)NamedTextColor.WHITE).font(BAR_FONT);
/* 37 */     return ((TextComponent)((TextComponent)((TextComponent)Component.empty()
/* 38 */       .append(background))
/* 39 */       .append(space(-(230 - margin))))
/* 40 */       .append((Component)Component.text(message, (TextColor)color)))
/* 41 */       .append(space(230 - margin - textWidth));
/*    */   }
/*    */   
/*    */   private static String drawBackground(int width) {
/* 45 */     StringBuilder builder = (new StringBuilder()).append('').append('');
/* 46 */     int center = width - 10;
/* 47 */     for (int i = CENTER_GLYPHS.length - 1; i >= 0; i--) {
/* 48 */       if ((center & 1 << i) != 0) {
/* 49 */         builder.append(CENTER_GLYPHS[i]).append('');
/*    */       }
/*    */     } 
/* 52 */     return builder.append('').append('').toString();
/*    */   }
/*    */   
/*    */   private static Component magazinePanel() {
/* 56 */     return Component.text("", (TextColor)NamedTextColor.WHITE)
/* 57 */       .font(MAGAZINE_FONT)
/* 58 */       .decoration(TextDecoration.ITALIC, false);
/*    */   }
/*    */   
/*    */   private static Component space(int width) {
/* 62 */     if (width == 0) {
/* 63 */       return (Component)Component.empty();
/*    */     }
/* 65 */     char glyph = (char)(((width > 0) ? 57344 : 61440) + Math.abs(width));
/* 66 */     return Component.text(String.valueOf(glyph)).font(SPACE_FONT);
/*    */   }
/*    */ }


/* Location:              C:\Users\signo\Downloads\0-ArmiAtl.jar!\org\example\AtlantisActionBar.class
 * Java compiler version: 21 (65.0)
 * JD-Core Version:       1.1.3
 */