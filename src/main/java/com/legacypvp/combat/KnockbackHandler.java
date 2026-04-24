package com.legacypvp.combat;

import com.legacypvp.LegacyConfig;
import com.legacypvp.LegacyPvpPlugin;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

public final class KnockbackHandler {

    private static final Enchantment KNOCKBACK_ENCHANT =
            RegistryAccess.registryAccess()
                    .getRegistry(RegistryKey.ENCHANTMENT)
                    .get(NamespacedKey.minecraft("knockback"));

    private final LegacyPvpPlugin plugin;
    private final LegacyConfig config;

    public KnockbackHandler(LegacyPvpPlugin plugin, LegacyConfig config) {
        this.plugin = plugin;
        this.config = config;
    }

    /**
     * Apply the 1.8.8 knockback formula to {@code victim} as if hit by
     * {@code attacker} holding {@code weapon}. This method must be called
     * after the vanilla knockback has been suppressed (see CombatListener),
     * otherwise the velocities will compound.
     */
    public void apply(LivingEntity victim, LivingEntity attacker, ItemStack weapon) {
        if (isFullyImmune(victim)) {
            return;
        }

        final Vector vel = victim.getVelocity();
        final Location aLoc = attacker.getLocation();
        final Location vLoc = victim.getLocation();

        // 1.8.8 passes (attacker - victim) to knockBack(); the formula then
        // subtracts it, so the victim is pushed AWAY from the attacker.
        double dx = aLoc.getX() - vLoc.getX();
        double dz = aLoc.getZ() - vLoc.getZ();
        double dist = Math.sqrt(dx * dx + dz * dz);

        if (dist < 1.0e-4) {
            final double yawRad = Math.toRadians(aLoc.getYaw());
            dx = Math.sin(yawRad);
            dz = -Math.cos(yawRad);
            dist = 1.0;
        }

        final double strength = config.getKbBase() * (1.0 - resistance(victim));
        final double yCap = config.getKbYCap();

        double vx = vel.getX() / 2.0 - (dx / dist) * strength;
        double vy = vel.getY() / 2.0 + strength;
        double vz = vel.getZ() / 2.0 - (dz / dist) * strength;
        if (vy > yCap) vy = yCap;

        int extraLevel = 0;
        if (weapon != null && KNOCKBACK_ENCHANT != null) {
            extraLevel += weapon.getEnchantmentLevel(KNOCKBACK_ENCHANT);
        }
        if (attacker instanceof Player p && p.isSprinting()) {
            extraLevel += 1;
        }
        if (extraLevel > 0) {
            final double yawRad = Math.toRadians(aLoc.getYaw());
            final double extra = extraLevel * config.getKbExtraPerLevel();
            vx += -Math.sin(yawRad) * extra;
            vy += config.getKbExtraY();
            vz += Math.cos(yawRad) * extra;
        }

        victim.setVelocity(new Vector(vx, vy, vz));

        if (config.isKbResetSprint() && attacker instanceof Player p && p.isSprinting()) {
            p.setSprinting(false);
        }

        if (config.isDebug()) {
            plugin.getLogger().info(String.format(
                    "[KB] %s -> %s  lvl=%d  out=(%.3f, %.3f, %.3f)",
                    attacker.getName(), victim.getName(), extraLevel, vx, vy, vz));
        }
    }

    private static double resistance(LivingEntity entity) {
        AttributeInstance a = entity.getAttribute(Attribute.KNOCKBACK_RESISTANCE);
        return a == null ? 0.0 : Math.max(0.0, Math.min(1.0, a.getValue()));
    }

    private static boolean isFullyImmune(LivingEntity entity) {
        AttributeInstance a = entity.getAttribute(Attribute.KNOCKBACK_RESISTANCE);
        return a != null && a.getValue() >= 1.0;
    }
}
