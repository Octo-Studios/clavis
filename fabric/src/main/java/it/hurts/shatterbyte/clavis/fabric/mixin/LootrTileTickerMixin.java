package it.hurts.shatterbyte.clavis.fabric.mixin;

import it.hurts.shatterbyte.clavis.common.compat.lootr.LockPostProcessor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Lootr 0.7 (Fabric port) converts vanilla loot containers in {@code TileTicker.serverTick}: it removes the vanilla
 * block, places its own and then calls {@code setLootTable(table, seed)} on the new block entity. Lootr 0.7 has no
 * post-processor API, so this hooks that call to add Clavis' per-player lock (see {@link LockPostProcessor}).
 * <p>
 * Optional: skipped when Lootr isn't installed, and {@code require = 0} so a Lootr update can't crash the game.
 */
@Pseudo
@Mixin(targets = "net.zestyblaze.lootr.block.entities.TileTicker", remap = false)
public class LootrTileTickerMixin {
    @Redirect(
            method = "serverTick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/entity/RandomizableContainerBlockEntity;setLootTable(Lnet/minecraft/resources/ResourceLocation;J)V",
                    remap = true
            ),
            require = 0
    )
    private static void clavis$onLootrConversion(RandomizableContainerBlockEntity blockEntity, ResourceLocation lootTable, long seed) {
        blockEntity.setLootTable(lootTable, seed);
        LockPostProcessor.process(blockEntity, lootTable, seed);
    }
}
