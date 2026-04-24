package com.legacypvp.listeners;

import com.legacypvp.combat.AttackSpeedHandler;
import com.legacypvp.combat.SwordBlockHandler;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public final class PlayerConnectionListener implements Listener {

    private final AttackSpeedHandler attackSpeedHandler;
    private final SwordBlockHandler swordBlockHandler;

    public PlayerConnectionListener(AttackSpeedHandler attackSpeedHandler,
                                    SwordBlockHandler swordBlockHandler) {
        this.attackSpeedHandler = attackSpeedHandler;
        this.swordBlockHandler = swordBlockHandler;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        attackSpeedHandler.apply(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        swordBlockHandler.clear(event.getPlayer());
    }
}
