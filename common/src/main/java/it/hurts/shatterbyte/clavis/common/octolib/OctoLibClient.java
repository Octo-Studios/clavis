package it.hurts.shatterbyte.clavis.common.octolib;

import it.hurts.shatterbyte.clavis.common.octolib.client.animation.TweenSystem;

/**
 * The client-side state from OctoLib 0.6.x {@code OctoLibClient} that Clavis relies on
 * (frame delta time and the tween thread). Driven by {@code OctoMinecraftMixin}.
 */
public final class OctoLibClient {
    public static long DELTA_NANOS;

    public static void init() {
        TweenSystem.init();
    }

    public static double getDeltaTime() {
        return DELTA_NANOS / 1000000000d;
    }
}
