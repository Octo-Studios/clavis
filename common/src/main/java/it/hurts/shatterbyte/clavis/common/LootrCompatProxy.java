package it.hurts.shatterbyte.clavis.common;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public interface LootrCompatProxy {
    Container getEmptyInventory(BlockEntity blockEntity, ServerPlayer player);
    boolean isLootrBlockEntity(BlockEntity blockEntity);
    void performOpen(BlockEntity blockEntity, ServerPlayer player);
    boolean isStateLootrBarrel(BlockState state);

    /**
     * Lootr (1.20.1) keeps the loot table and seed in its own fields instead of the vanilla ones.
     */
    @Nullable ResourceLocation getLootTable(BlockEntity blockEntity);
    long getLootSeed(BlockEntity blockEntity);
}
