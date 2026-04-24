package com.legacypvp.combat;

import com.legacypvp.LegacyConfig;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public final class WeaponUtil {

    private final LegacyConfig config;

    public WeaponUtil(LegacyConfig config) {
        this.config = config;
    }

    public boolean isModernWeapon(ItemStack item) {
        if (item == null) return false;
        Material type = item.getType();
        if (type == Material.AIR) return false;
        return config.getModernWeapons().contains(type);
    }

    public boolean isSword(ItemStack item) {
        if (item == null) return false;
        return switch (item.getType()) {
            case WOODEN_SWORD, STONE_SWORD, IRON_SWORD, GOLDEN_SWORD,
                 DIAMOND_SWORD, NETHERITE_SWORD -> true;
            default -> false;
        };
    }
}
