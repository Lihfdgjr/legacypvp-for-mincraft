package com.legacypvp.combat;

import com.legacypvp.LegacyConfig;
import org.bukkit.entity.Player;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tracks 1.8-style sword blocking.
 *
 * The client sends USE_ITEM packets repeatedly while right-click is held,
 * which surface as repeated PlayerInteractEvents. Each interaction refreshes
 * the blocking window by {@link LegacyConfig#getSwordBlockHoldTicks()}. The
 * state expires naturally once the player releases the button.
 */
public final class SwordBlockHandler {

    private final LegacyConfig config;
    private final ConcurrentMap<UUID, Long> blockingUntilTick = new ConcurrentHashMap<>();

    public SwordBlockHandler(LegacyConfig config) {
        this.config = config;
    }

    public void markBlocking(Player player, long currentTick) {
        blockingUntilTick.put(player.getUniqueId(), currentTick + config.getSwordBlockHoldTicks());
    }

    public void clear(Player player) {
        blockingUntilTick.remove(player.getUniqueId());
    }

    public boolean isBlocking(Player player, long currentTick) {
        Long until = blockingUntilTick.get(player.getUniqueId());
        if (until == null) return false;
        if (currentTick > until) {
            blockingUntilTick.remove(player.getUniqueId());
            return false;
        }
        return true;
    }
}
