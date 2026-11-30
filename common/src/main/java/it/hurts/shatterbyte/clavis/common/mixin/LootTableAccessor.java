package it.hurts.shatterbyte.clavis.common.mixin;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;

/**
 * Members that are identical on vanilla (Fabric) and Forge in 1.20.1.
 * {@code pools} is an array on vanilla but a List on Forge, so it lives in a per-platform accessor.
 */
@Mixin(LootTable.class)
public interface LootTableAccessor {
    @Accessor
    @Nullable ResourceLocation getRandomSequence();

    @Invoker("getRandomItems")
    ObjectArrayList<ItemStack> invokeGetRandomItems(LootContext context);

    @Invoker("shuffleAndSplitItems")
    void invokeShuffleAndSplitItems(ObjectArrayList<ItemStack> stacks, int emptySlotsCount, RandomSource random);

    @Invoker("getAvailableSlots")
    List<Integer> invokeGetAvailableSlots(Container inventory, RandomSource random);

    @Accessor
    LootContextParamSet getParamSet();

    @Accessor
    LootItemFunction[] getFunctions();
}
