package it.hurts.shatterbyte.clavis.forge;

import com.mojang.authlib.GameProfile;
import dev.architectury.platform.Platform;
import it.hurts.octostudios.octolib.OctoLib;
import it.hurts.shatterbyte.clavis.common.DummyLootrCompat;
import it.hurts.shatterbyte.clavis.common.LootrCompatProxy;
import it.hurts.shatterbyte.clavis.common.data.LootUtils;
import it.hurts.shatterbyte.clavis.common.mixin.LootPoolAccessor;
import it.hurts.shatterbyte.clavis.common.mixin.LootTableAccessor;
import it.hurts.shatterbyte.clavis.forge.mixin.ForgeLootTableAccessor;
import lombok.SneakyThrows;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraftforge.common.util.FakePlayer;

import java.lang.reflect.Constructor;
import java.util.*;

public class PlatformLootImpl {
    private static final UUID DEFAULT_UUID = UUID.fromString("41C82C87-7AfB-4024-BA57-13D2C99CAE77");
    private static final GameProfile DEFAULT_PROFILE = new GameProfile(DEFAULT_UUID, "[Minecraft]");

    private static Map<ServerLevel, Player> PLAYER_CACHE = new HashMap<>();

    public static Player getFakePlayer(ServerLevel level) {
        if (!PLAYER_CACHE.containsKey(level)) {
            PLAYER_CACHE.put(level, new FakePlayer(level, DEFAULT_PROFILE));
        }

        return PLAYER_CACHE.get(level);
    }

    @SneakyThrows
    public static LootTable stripTreasureMaps(LootTable lootTable, ResourceLocation lootTableId) {
        List<LootPool> filteredPools = new ArrayList<>();
        LootTableAccessor lootTableAccessor = (LootTableAccessor) lootTable;

        // Forge patches LootPool: rolls are mutable and pools carry a name
        Constructor<LootPool> poolConstructor = LootPool.class.getDeclaredConstructor(LootPoolEntryContainer[].class, LootItemCondition[].class, LootItemFunction[].class, NumberProvider.class, NumberProvider.class, String.class);
        poolConstructor.setAccessible(true);

        for (LootPool pool : ((ForgeLootTableAccessor) lootTable).clavis$getPools()) {
            List<LootPoolEntryContainer> filteredEntries = new ArrayList<>();
            LootPoolAccessor accessor = ((LootPoolAccessor) pool);
            for (LootPoolEntryContainer entry : accessor.clavis$getEntries()) {
                if (!LootUtils.isTreasureMapEntry(entry)) {
                    filteredEntries.add(entry);
                }
            }

            if (filteredEntries.isEmpty()) {
                continue;
            }

            LootPool lootPool = poolConstructor.newInstance(
                    filteredEntries.toArray(new LootPoolEntryContainer[0]),
                    accessor.clavis$getConditions(),
                    accessor.clavis$getFunctions(),
                    accessor.clavis$getRolls(),
                    accessor.clavis$getBonusRolls(),
                    pool.getName()
            );

            filteredPools.add(lootPool);
        }

        Constructor<LootTable> constructor = LootTable.class.getDeclaredConstructor(LootContextParamSet.class, ResourceLocation.class, LootPool[].class, LootItemFunction[].class);
        constructor.setAccessible(true);
        LootTable table = constructor.newInstance(lootTableAccessor.getParamSet(), lootTableAccessor.getRandomSequence(), filteredPools.toArray(new LootPool[0]), lootTableAccessor.getFunctions());
        table.setLootTableId(lootTableId);
        return table;
    }

    public static LootrCompatProxy createLootrCompat() {
        if (!Platform.isModLoaded("lootr")) {
            return new DummyLootrCompat();
        }

        try {
            // Loaded reflectively so Lootr classes are only touched when Lootr is present
            return (LootrCompatProxy) Class.forName("it.hurts.shatterbyte.clavis.forge.compat.ActualLootrCompat").getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException | LinkageError e) {
            OctoLib.LOGGER.error("Failed to enable Clavis' Lootr compat, falling back to vanilla behavior", e);
            return new DummyLootrCompat();
        }
    }
}
