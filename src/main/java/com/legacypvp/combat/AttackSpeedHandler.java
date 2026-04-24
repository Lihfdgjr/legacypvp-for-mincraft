package com.legacypvp.combat;

import com.legacypvp.LegacyConfig;
import com.legacypvp.LegacyPvpPlugin;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class AttackSpeedHandler {

    private final LegacyPvpPlugin plugin;
    private final LegacyConfig config;
    private final NamespacedKey modifierKey;

    public AttackSpeedHandler(LegacyPvpPlugin plugin, LegacyConfig config) {
        this.plugin = plugin;
        this.config = config;
        this.modifierKey = new NamespacedKey(plugin, "attack_speed");
    }

    public void apply(Player player) {
        AttributeInstance attr = player.getAttribute(Attribute.ATTACK_SPEED);
        if (attr == null) return;

        removeOwnModifiers(attr);

        AttributeModifier modifier = new AttributeModifier(
                modifierKey,
                config.getAttackSpeedValue(),
                AttributeModifier.Operation.ADD_NUMBER
        );
        attr.addModifier(modifier);

        if (config.isDebug()) {
            plugin.getLogger().info("Applied legacy attack speed to "
                    + player.getName() + " (value=" + attr.getValue() + ")");
        }
    }

    public void remove(Player player) {
        AttributeInstance attr = player.getAttribute(Attribute.ATTACK_SPEED);
        if (attr == null) return;
        removeOwnModifiers(attr);
    }

    private void removeOwnModifiers(AttributeInstance attr) {
        List<AttributeModifier> toRemove = new ArrayList<>();
        for (AttributeModifier m : attr.getModifiers()) {
            if (modifierKey.equals(m.getKey())) {
                toRemove.add(m);
            }
        }
        for (AttributeModifier m : toRemove) {
            attr.removeModifier(m);
        }
    }
}
