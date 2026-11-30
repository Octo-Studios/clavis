package it.hurts.shatterbyte.clavis.forge.mixin;

import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

/**
 * Forge patches {@code LootTable.pools} from an array into a List.
 */
@Mixin(LootTable.class)
public interface ForgeLootTableAccessor {
    @Accessor("pools")
    List<LootPool> clavis$getPools();
}
