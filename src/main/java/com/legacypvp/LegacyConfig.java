package com.legacypvp;

import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class LegacyConfig {

    public static final int CURRENT_SCHEMA = 1;

    private final LegacyPvpPlugin plugin;

    private int schemaVersion;
    private boolean enabled;

    private double attackSpeedValue;

    private double kbBase;
    private double kbYCap;
    private double kbExtraPerLevel;
    private double kbExtraY;
    private boolean kbResetSprint;

    private boolean disableSweepForLegacy;
    private boolean swordBlockEnabled;
    private double swordBlockMultiplier;
    private int swordBlockHoldTicks;
    private boolean swordBlockLegacyAttackersOnly;

    private Set<Material> modernWeapons = EnumSet.noneOf(Material.class);

    private boolean debug;

    public LegacyConfig(LegacyPvpPlugin plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        plugin.reloadConfig();
        FileConfiguration c = plugin.getConfig();

        schemaVersion = c.getInt("config-version", CURRENT_SCHEMA);
        if (schemaVersion != CURRENT_SCHEMA) {
            plugin.getLogger().warning("config-version " + schemaVersion
                    + " differs from expected " + CURRENT_SCHEMA
                    + ". Defaults will be used for missing keys.");
        }

        enabled = c.getBoolean("enabled", true);

        attackSpeedValue = c.getDouble("attack-speed.value", 1024.0);

        kbBase = c.getDouble("knockback.base-strength", 0.4);
        kbYCap = c.getDouble("knockback.base-y-cap", 0.4);
        kbExtraPerLevel = c.getDouble("knockback.extra-per-level", 0.5);
        kbExtraY = c.getDouble("knockback.extra-y", 0.1);
        kbResetSprint = c.getBoolean("knockback.reset-sprint-on-hit", true);

        disableSweepForLegacy = c.getBoolean("damage.disable-sweep-for-legacy", true);
        swordBlockEnabled = c.getBoolean("damage.sword-block.enabled", true);
        swordBlockMultiplier = clamp(c.getDouble("damage.sword-block.damage-multiplier", 0.5), 0.0, 1.0);
        swordBlockHoldTicks = Math.max(1, c.getInt("damage.sword-block.hold-ticks", 10));
        swordBlockLegacyAttackersOnly = c.getBoolean("damage.sword-block.legacy-attackers-only", true);

        modernWeapons = EnumSet.noneOf(Material.class);
        List<String> modernList = c.getStringList("modern-weapons");
        if (modernList.isEmpty()) {
            // Schema-sane defaults if the list is missing.
            modernList = List.of("TRIDENT", "MACE");
        }
        for (String raw : modernList) {
            if (raw == null) continue;
            try {
                modernWeapons.add(Material.valueOf(raw.toUpperCase(Locale.ROOT)));
            } catch (IllegalArgumentException ex) {
                plugin.getLogger().warning("Unknown material in modern-weapons: " + raw);
            }
        }

        debug = c.getBoolean("logging.debug", false);
    }

    private static double clamp(double v, double lo, double hi) {
        if (v < lo) return lo;
        if (v > hi) return hi;
        return v;
    }

    public int getSchemaVersion() { return schemaVersion; }
    public boolean isEnabled() { return enabled; }

    public double getAttackSpeedValue() { return attackSpeedValue; }

    public double getKbBase() { return kbBase; }
    public double getKbYCap() { return kbYCap; }
    public double getKbExtraPerLevel() { return kbExtraPerLevel; }
    public double getKbExtraY() { return kbExtraY; }
    public boolean isKbResetSprint() { return kbResetSprint; }

    public boolean isDisableSweepForLegacy() { return disableSweepForLegacy; }
    public boolean isSwordBlockEnabled() { return swordBlockEnabled; }
    public double getSwordBlockMultiplier() { return swordBlockMultiplier; }
    public int getSwordBlockHoldTicks() { return swordBlockHoldTicks; }
    public boolean isSwordBlockLegacyAttackersOnly() { return swordBlockLegacyAttackersOnly; }

    public Set<Material> getModernWeapons() { return modernWeapons; }

    public boolean isDebug() { return debug; }
}
