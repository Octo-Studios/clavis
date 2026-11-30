package it.hurts.shatterbyte.clavis.common.mixin;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 1.20.1 has no {@code RandomizableContainer} interface, and the loot table fields have no getters.
 */
@Mixin(RandomizableContainerBlockEntity.class)
public interface RandomizableContainerAccessor {
    @Accessor("lootTable")
    @Nullable ResourceLocation clavis$getLootTable();

    @Accessor("lootTable")
    void clavis$setLootTable(@Nullable ResourceLocation lootTable);

    @Accessor("lootTableSeed")
    long clavis$getLootTableSeed();
}
