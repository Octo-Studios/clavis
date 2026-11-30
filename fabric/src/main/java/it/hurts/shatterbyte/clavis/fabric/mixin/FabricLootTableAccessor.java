package it.hurts.shatterbyte.clavis.fabric.mixin;

import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Vanilla 1.20.1 stores {@code LootTable.pools} as an array (Forge patches it into a List).
 */
@Mixin(LootTable.class)
public interface FabricLootTableAccessor {
    @Accessor("pools")
    LootPool[] clavis$getPools();
}
