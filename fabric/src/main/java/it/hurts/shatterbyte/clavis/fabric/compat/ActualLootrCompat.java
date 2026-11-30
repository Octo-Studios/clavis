package it.hurts.shatterbyte.clavis.fabric.compat;

import it.hurts.shatterbyte.clavis.common.LootrCompatProxy;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.zestyblaze.lootr.api.LootrAPI;
import net.zestyblaze.lootr.api.blockentity.ILootBlockEntity;
import net.zestyblaze.lootr.block.LootrBarrelBlock;
import org.jetbrains.annotations.Nullable;

/**
 * Lootr 0.7.x (Fabric port, net.zestyblaze.lootr) compat. Only loaded when Lootr is installed.
 */
public class ActualLootrCompat implements LootrCompatProxy {
    @Override
    public Container getEmptyInventory(BlockEntity blockEntity, ServerPlayer player) {
        if (blockEntity instanceof ILootBlockEntity lootrBlockEntity && blockEntity instanceof RandomizableContainerBlockEntity container) {
            // Creating the per-player inventory with a no-op filler leaves it empty for Clavis to fill
            return LootrAPI.getInventory(blockEntity.getLevel(), lootrBlockEntity.getTileId(), blockEntity.getBlockPos(), player, container,
                    (player1, inventory, table, seed) -> {}, lootrBlockEntity::getTable, lootrBlockEntity::getSeed);
        }

        return null;
    }

    @Override
    public boolean isLootrBlockEntity(BlockEntity blockEntity) {
        return blockEntity instanceof ILootBlockEntity;
    }

    @Override
    public void performOpen(BlockEntity blockEntity, ServerPlayer player) {
        // Same as what Lootr does when a player opens the container for the first time
        if (blockEntity instanceof ILootBlockEntity lootrBlockEntity && lootrBlockEntity.getOpeners().add(player.getUUID())) {
            blockEntity.setChanged();
            lootrBlockEntity.updatePacketViaState();
        }
    }

    @Override
    public boolean isStateLootrBarrel(BlockState state) {
        return state.getBlock() instanceof LootrBarrelBlock;
    }

    @Override
    public @Nullable ResourceLocation getLootTable(BlockEntity blockEntity) {
        return blockEntity instanceof ILootBlockEntity lootrBlockEntity ? lootrBlockEntity.getTable() : null;
    }

    @Override
    public long getLootSeed(BlockEntity blockEntity) {
        return blockEntity instanceof ILootBlockEntity lootrBlockEntity ? lootrBlockEntity.getSeed() : 0;
    }
}
