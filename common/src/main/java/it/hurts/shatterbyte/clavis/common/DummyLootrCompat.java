package it.hurts.shatterbyte.clavis.common;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class DummyLootrCompat implements LootrCompatProxy {
    @Override
    public Container getEmptyInventory(BlockEntity blockEntity, ServerPlayer player) {
        return null;
    }

    @Override
    public boolean isLootrBlockEntity(BlockEntity blockEntity) {
        return false;
    }

    @Override
    public void performOpen(BlockEntity blockEntity, ServerPlayer player) {

    }

    @Override
    public boolean isStateLootrBarrel(BlockState state) {
        return false;
    }

    @Override
    public @Nullable ResourceLocation getLootTable(BlockEntity blockEntity) {
        return null;
    }

    @Override
    public long getLootSeed(BlockEntity blockEntity) {
        return 0;
    }
}
