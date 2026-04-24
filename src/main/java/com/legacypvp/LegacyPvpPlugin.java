package com.legacypvp;

import com.legacypvp.combat.AttackSpeedHandler;
import com.legacypvp.combat.CombatListener;
import com.legacypvp.combat.KnockbackHandler;
import com.legacypvp.combat.SwordBlockHandler;
import com.legacypvp.combat.WeaponUtil;
import com.legacypvp.command.LegacyPvpCommand;
import com.legacypvp.listeners.PlayerConnectionListener;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class LegacyPvpPlugin extends JavaPlugin {

    private LegacyConfig legacyConfig;
    private AttackSpeedHandler attackSpeedHandler;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        legacyConfig = new LegacyConfig(this);
        legacyConfig.reload();

        WeaponUtil weaponUtil = new WeaponUtil(legacyConfig);
        KnockbackHandler knockbackHandler = new KnockbackHandler(this, legacyConfig);
        SwordBlockHandler swordBlockHandler = new SwordBlockHandler(legacyConfig);
        attackSpeedHandler = new AttackSpeedHandler(this, legacyConfig);

        Bukkit.getPluginManager().registerEvents(
                new CombatListener(this, legacyConfig, weaponUtil, knockbackHandler, swordBlockHandler), this);
        Bukkit.getPluginManager().registerEvents(
                new PlayerConnectionListener(attackSpeedHandler, swordBlockHandler), this);

        PluginCommand cmd = getCommand("legacypvp");
        if (cmd != null) {
            LegacyPvpCommand handler = new LegacyPvpCommand(this, legacyConfig, attackSpeedHandler);
            cmd.setExecutor(handler);
            cmd.setTabCompleter(handler);
        }

        for (Player player : Bukkit.getOnlinePlayers()) {
            attackSpeedHandler.apply(player);
        }

        getLogger().info("LegacyPvp enabled. 1.8.8 combat active, Trident/Mace preserved.");
    }

    @Override
    public void onDisable() {
        if (attackSpeedHandler != null) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                attackSpeedHandler.remove(player);
            }
        }
        getLogger().info("LegacyPvp disabled.");
    }

    public LegacyConfig getLegacyConfig() {
        return legacyConfig;
    }
}
