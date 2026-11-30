package it.hurts.shatterbyte.clavis.common.mixin;

import it.hurts.shatterbyte.clavis.common.LockManager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RandomizableContainerBlockEntity.class)
public abstract class RandomizableContainerMixin {
    @Inject(method = "unpackLootTable", at = @At("HEAD"), cancellable = true)
    private void injected(@Nullable Player player, CallbackInfo ci) {
        BlockEntity blockEntity = (BlockEntity) (Object) this;

        if (LockManager.isLocked(blockEntity.getLevel(), player, blockEntity.getBlockPos())) {
            ci.cancel();
        }
    }
}
