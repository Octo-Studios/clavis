package it.hurts.shatterbyte.clavis.common.compat.lootr;

import it.hurts.shatterbyte.clavis.common.Clavis;
import it.hurts.shatterbyte.clavis.common.LockManager;
import it.hurts.shatterbyte.clavis.common.data.Box;
import it.hurts.shatterbyte.clavis.common.data.Lock;
import it.hurts.shatterbyte.clavis.common.data.LootUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;

import java.util.UUID;

/**
 * Called when Lootr (0.7.x, 1.20.1) converts a vanilla loot container into a Lootr one and hands it its
 * loot table. Lootr 0.7 has no {@code ILootrBlockEntityProcessor}, so each platform redirects the
 * {@code setLootTable} call inside Lootr's {@code TileTicker.serverTick} to here.
 */
public class LockPostProcessor {
    public static void process(RandomizableContainerBlockEntity blockEntity, ResourceLocation lootTable, long seed) {
        if (lootTable == null || !(blockEntity.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }

        BlockPos entityPos = blockEntity.getBlockPos();

        LockManager.getLocksAt(serverLevel, null, entityPos).forEach(lock -> LockManager.removeLock(serverLevel, lock));

        float difficulty = (float) LootUtils.calculateDifficulty(serverLevel, entityPos, lootTable, seed, blockEntity.getContainerSize(), 20, false, null);

        if (difficulty < Clavis.CONFIG.getDifficultyThreshold()) {
            return;
        }

        LockManager.addLock(serverLevel, new Lock(UUID.randomUUID(), new Box(entityPos), difficulty, seed, true));
    }
}
