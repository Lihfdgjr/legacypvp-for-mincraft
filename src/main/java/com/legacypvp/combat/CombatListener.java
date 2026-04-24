package com.legacypvp.combat;

import com.legacypvp.LegacyConfig;
import com.legacypvp.LegacyPvpPlugin;
import io.papermc.paper.event.entity.EntityKnockbackEvent;
import io.papermc.paper.event.entity.EntityPushedByEntityAttackEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The single source of truth for 1.8-vs-modern weapon routing.
 *
 * Event chain for a melee hit:
 *   1. EntityDamageByEntityEvent              (ENTITY_ATTACK)      => sword-block reduction
 *   2. EntityDamageByEntityEvent              (ENTITY_SWEEP_ATTACK)=> cancelled for legacy weapons
 *   3. EntityKnockbackEvent                   (ENTITY_ATTACK, base)=> cancelled for legacy weapons
 *   4. Our KnockbackHandler applies 1.8 velocity
 *   5. EntityKnockbackEvent                   (ENTITY_ATTACK, extra=> cancelled (deduped)
 *
 * Modern weapons (Trident, Mace) fall through every handler untouched so mace
 * smash shockwaves, wind burst, density scaling and trident throws stay vanilla.
 */
public final class CombatListener implements Listener {

    private final LegacyPvpPlugin plugin;
    private final LegacyConfig config;
    private final WeaponUtil weaponUtil;
    private final KnockbackHandler knockbackHandler;
    private final SwordBlockHandler swordBlockHandler;

    private final Set<UUID> kbProcessedThisTick = ConcurrentHashMap.newKeySet();

    public CombatListener(LegacyPvpPlugin plugin,
                          LegacyConfig config,
                          WeaponUtil weaponUtil,
                          KnockbackHandler knockbackHandler,
                          SwordBlockHandler swordBlockHandler) {
        this.plugin = plugin;
        this.config = config;
        this.weaponUtil = weaponUtil;
        this.knockbackHandler = knockbackHandler;
        this.swordBlockHandler = swordBlockHandler;
    }

    // ---------------------------------------------------------------- KB ----

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onKnockback(EntityPushedByEntityAttackEvent event) {
        if (!config.isEnabled()) return;
        if (event.getCause() != EntityKnockbackEvent.Cause.ENTITY_ATTACK) return;
        if (!(event.getEntity() instanceof LivingEntity victim)) return;

        Entity source = event.getPushedBy();
        if (!(source instanceof LivingEntity attacker)) return;

        ItemStack weapon = attackerWeapon(attacker);
        if (weaponUtil.isModernWeapon(weapon)) {
            return;
        }

        UUID victimId = victim.getUniqueId();
        if (!kbProcessedThisTick.add(victimId)) {
            event.setCancelled(true);
            return;
        }
        Bukkit.getScheduler().runTask(plugin, () -> kbProcessedThisTick.remove(victimId));

        event.setCancelled(true);
        knockbackHandler.apply(victim, attacker, weapon);
    }

    // ------------------------------------------------------------- sweep ----

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onSweep(EntityDamageByEntityEvent event) {
        if (!config.isEnabled()) return;
        if (!config.isDisableSweepForLegacy()) return;
        if (event.getCause() != DamageCause.ENTITY_SWEEP_ATTACK) return;
        if (!(event.getDamager() instanceof Player attacker)) return;

        if (weaponUtil.isModernWeapon(attacker.getInventory().getItemInMainHand())) return;

        event.setCancelled(true);
    }

    // ------------------------------------------------------- sword block ----

    @EventHandler(ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        if (!config.isEnabled()) return;
        if (!config.isSwordBlockEnabled()) return;
        if (event.getHand() != EquipmentSlot.HAND) return;
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        if (!weaponUtil.isSword(item)) return;

        swordBlockHandler.markBlocking(player, currentTick());
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onMeleeDamageBlockReduction(EntityDamageByEntityEvent event) {
        if (!config.isEnabled()) return;
        if (!config.isSwordBlockEnabled()) return;
        if (event.getCause() != DamageCause.ENTITY_ATTACK) return;
        if (!(event.getEntity() instanceof Player victim)) return;
        if (!swordBlockHandler.isBlocking(victim, currentTick())) return;
        if (!weaponUtil.isSword(victim.getInventory().getItemInMainHand())) return;

        if (config.isSwordBlockLegacyAttackersOnly()
                && event.getDamager() instanceof LivingEntity attacker
                && weaponUtil.isModernWeapon(attackerWeapon(attacker))) {
            return;
        }

        double before = event.getFinalDamage();
        event.setDamage(event.getDamage() * config.getSwordBlockMultiplier());
        if (config.isDebug()) {
            plugin.getLogger().info(String.format(
                    "[BLOCK] %s reduced dmg %.2f -> %.2f",
                    victim.getName(), before, event.getFinalDamage()));
        }
    }

    // ----------------------------------------------------------- helpers ----

    private ItemStack attackerWeapon(LivingEntity attacker) {
        if (attacker.getEquipment() == null) return null;
        return attacker.getEquipment().getItemInMainHand();
    }

    private static long currentTick() {
        try {
            return Bukkit.getServer().getCurrentTick();
        } catch (NoSuchMethodError e) {
            return System.currentTimeMillis() / 50L;
        }
    }
}
