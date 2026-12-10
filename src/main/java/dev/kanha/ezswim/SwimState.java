package dev.kanha.ezswim;

import net.minecraft.world.entity.player.Player;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Per-player scratch state. Keys are weak so quitting players do not leak.
 * All access happens on the server thread inside tick, so no synchronisation needed.
 */
public final class SwimState {

    private static final Map<Player, SwimState> STORE = new WeakHashMap<>();

    public int graceTicks;
    public int outOfWaterTicks;
    public boolean wasSwimming;

    public static SwimState of(Player player) {
        return STORE.computeIfAbsent(player, p -> new SwimState());
    }

    public void reset() {
        graceTicks = 0;
        outOfWaterTicks = 0;
        wasSwimming = false;
    }

    private SwimState() {}
}
