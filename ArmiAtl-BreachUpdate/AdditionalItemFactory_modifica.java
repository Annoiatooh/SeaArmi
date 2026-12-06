// Aggiungi questi metodi in org/example/AdditionalItemFactory.java

public ItemStack createFireAxe() {
    ItemStack item = new ItemStack(Material.IRON_AXE);
    ItemMeta meta = item.getItemMeta();
    if (meta != null) {
        meta.displayName(Component.text("Ascia Vigili del Fuoco").decoration(TextDecoration.ITALIC, false));
        meta.setCustomModelData(1);
        meta.setMaxStackSize(1);
        meta.getPersistentDataContainer().set(typeKey, PersistentDataType.STRING, "ascia_vdf");
        item.setItemMeta(meta);
    }
    return item;
}

public ItemStack createCrowbar() {
    return createStick("Piede di porco", 65, "piede_di_porco");
}

public ItemStack createBatteringRam() {
    return createStick("Ariete", 66, "ariete");
}
