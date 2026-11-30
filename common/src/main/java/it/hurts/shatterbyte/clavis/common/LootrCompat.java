package it.hurts.shatterbyte.clavis.common;

import it.hurts.shatterbyte.clavis.PlatformLoot;

public class LootrCompat {
    public static LootrCompatProxy COMPAT = new DummyLootrCompat();

    public static void init() {
        COMPAT = PlatformLoot.createLootrCompat();
    }
}
