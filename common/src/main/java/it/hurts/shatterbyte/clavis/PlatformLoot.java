package it.hurts.shatterbyte.clavis;

import dev.architectury.injectables.annotations.ExpectPlatform;
import it.hurts.shatterbyte.clavis.common.LootrCompatProxy;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.loot.LootTable;

public class PlatformLoot {
    @ExpectPlatform
    public static Player getFakePlayer(ServerLevel level) {
        throw new RuntimeException("No platform-specific fake player found");
    }

    @ExpectPlatform
    public static LootTable stripTreasureMaps(LootTable lootTable, ResourceLocation lootTableId) {
        throw new RuntimeException("No platform-specific treasure map stripping method found");
    }

    /**
     * Lootr is a different port per loader on 1.20.1 (Forge: noobanidus.mods.lootr, Fabric: net.zestyblaze.lootr),
     * so each platform provides its own compat (or a dummy when Lootr isn't installed).
     */
    @ExpectPlatform
    public static LootrCompatProxy createLootrCompat() {
        throw new RuntimeException("No platform-specific Lootr compat found");
    }
}
