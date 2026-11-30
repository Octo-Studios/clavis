package it.hurts.shatterbyte.clavis.common.mixin;

import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Fields that are identical on vanilla (Fabric) and Forge in 1.20.1.
 * The constructor differs per platform (Forge adds a pool name), see each platform's PlatformLootImpl.
 */
@Mixin(LootPool.class)
public interface LootPoolAccessor {
    @Accessor("functions")
    LootItemFunction[] clavis$getFunctions();

    @Accessor("entries")
    LootPoolEntryContainer[] clavis$getEntries();

    @Accessor("conditions")
    LootItemCondition[] clavis$getConditions();

    @Accessor("rolls")
    NumberProvider clavis$getRolls();

    @Accessor("bonusRolls")
    NumberProvider clavis$getBonusRolls();
}
