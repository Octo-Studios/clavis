package it.hurts.shatterbyte.clavis.common.data;

import it.hurts.shatterbyte.clavis.PlatformLoot;
import it.hurts.shatterbyte.clavis.common.Clavis;
import it.hurts.shatterbyte.clavis.common.LockManager;
import it.hurts.shatterbyte.clavis.common.LootrCompat;
import it.hurts.shatterbyte.clavis.common.mixin.LootPoolSingletonContainerAccessor;
import it.hurts.shatterbyte.clavis.common.mixin.LootTableAccessor;
import it.hurts.shatterbyte.clavis.common.mixin.RandomizableContainerAccessor;
import it.hurts.octostudios.octolib.OctoLib;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Function;

public class LootUtils {
    public static void shrinkStacks(ObjectArrayList<ItemStack> stacks, double factor, RandomSource random) {
        if (factor <= 0) {
            stacks.clear();
            return;
        }

        for (int i = stacks.size() - 1; i >= 0; i--) {
            ItemStack stack = stacks.get(i);
            int original = stack.getCount();
            double scaled = original * factor;
            int base = (int) Math.floor(scaled);

            if (random.nextDouble() < (scaled - base)) {
                base++;
            }
            if (base <= 0) {
                stacks.remove(i);
            } else {
                stack.setCount(base);
            }
        }
    }

    /**
     * The loot table of a container, taking Lootr's own storage into account.
     */
    @Nullable
    public static ResourceLocation getLootTable(RandomizableContainerBlockEntity container) {
        if (LootrCompat.COMPAT.isLootrBlockEntity(container)) {
            return LootrCompat.COMPAT.getLootTable(container);
        }

        return ((RandomizableContainerAccessor) container).clavis$getLootTable();
    }

    /**
     * The loot table seed of a container, taking Lootr's own storage into account.
     */
    public static long getLootTableSeed(RandomizableContainerBlockEntity container) {
        if (LootrCompat.COMPAT.isLootrBlockEntity(container)) {
            return LootrCompat.COMPAT.getLootSeed(container);
        }

        return ((RandomizableContainerAccessor) container).clavis$getLootTableSeed();
    }

    public static double calculateDifficulty(ServerLevel level, BlockPos pos, RandomizableContainerBlockEntity container, int randomIterations, boolean debug, @Nullable CommandSourceStack source) {
        return calculateDifficulty(level, pos, getLootTable(container), getLootTableSeed(container), container.getContainerSize(), randomIterations, debug, source);
    }

    public static double calculateDifficulty(ServerLevel level, BlockPos pos, @Nullable ResourceLocation lootTableId, long lootTableSeed, int containerSize, int randomIterations, boolean debug, @Nullable CommandSourceStack source) {
        if (debug) {
            source.sendSystemMessage(Component.literal("CALCULATING..."));
        }

        double value = 0f;
        int totalIterations = 0;
        Random random = new Random(lootTableSeed);

        if (lootTableId == null) {
            return 0;
        }

        LootTable rawLootTable = getLootTableSafe(level, lootTableId);
        if (rawLootTable == null) {
            return 0;
        }

        LootTable noMapsTable = PlatformLoot.stripTreasureMaps(rawLootTable, lootTableId);
        LootTableAccessor accessor = (LootTableAccessor) noMapsTable;

        //Player fakePlayer = PlatformLoot.getFakePlayer(level);

        LootParams.Builder baseBuilder = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withLuck(0);
                //.withParameter(LootContextParams.THIS_ENTITY, fakePlayer);

        Function<Long, LootContext> makeCtx = createLootContextFactory(baseBuilder, accessor);

        do {
            if (debug) {
                source.sendSystemMessage(Component.literal("Iteration: "+totalIterations).withStyle(ChatFormatting.BOLD, ChatFormatting.BLUE));
            }

            long currentSeed = totalIterations > 0 ? random.nextLong() : lootTableSeed;

            LootContext actualLootContext = makeCtx.apply(currentSeed);
            RandomSource randomSource = actualLootContext.getRandom();

            ObjectArrayList<ItemStack> actualItems = new ObjectArrayList<>();
            try {
                actualItems = buildMainItemList(accessor, makeCtx, actualLootContext, currentSeed, 1f, randomSource);
            } catch (NoSuchElementException e) {
                OctoLib.LOGGER.error("Failed to calculate lock difficulty: {}", e.getMessage());
            }
            actualItems.size(Math.min(actualItems.size(), containerSize));

            double iterationValue = 0d;
            for (ItemStack stack : actualItems) {
                if (stack == null) {
                    continue;
                }

                double stackValue = ItemValues.getValue(stack);

                if (debug) {
                    source.sendSystemMessage(Component.literal("  ").append(stack.getDisplayName().copy().append(" x"+stack.getCount()+": ").append(Component.literal(String.format("%.2f", stackValue)).withStyle(ChatFormatting.GOLD))));
                }

                iterationValue += stackValue;
            }

            if (debug) {
                source.sendSystemMessage(Component.literal("  Iteration "+totalIterations+" value: "+String.format("%.2f", iterationValue)));
            }
            totalIterations++;
            value += iterationValue;
        } while (totalIterations < randomIterations);

        if (debug) {
            source.sendSystemMessage(Component.literal("Finished iterating. Total value: "+String.format("%.3f", value)));
        }

        value /= totalIterations;

        if (debug) {
            source.sendSystemMessage(Component.literal("Dividing by number of iterations ("+totalIterations+"): "+String.format("%.3f", value)));
        }

        double bottomOffset = Clavis.CONFIG.getItemValueRange().getMin();
        double topValue = Clavis.CONFIG.getItemValueRange().getMax() - bottomOffset;
        double unclampedDifficulty = (value / topValue)
                * Clavis.CONFIG.getGlobalDifficultyMultiplier()
                * Clavis.CONFIG.getLootTableMultiplier().getOrDefault(lootTableId.toString(), 1d);

        return Mth.clamp(unclampedDifficulty, 0.01d, Clavis.CONFIG.getUpperDifficultyClamp());
    }

    private static final long SEED_STEP = 31571L;

    public static void unlockWithQuality(ServerLevel level, ServerPlayer player, BlockPos blockPos, Lock lock, float quality) {
        LockManager.unlock(level, player, lock);

        // validate block entity and loot table
        if (!(level.getBlockEntity(blockPos) instanceof RandomizableContainerBlockEntity randomizable)) {
            return;
        }

        ResourceLocation resourceKey = getLootTable(randomizable);
        if (resourceKey == null) {
            return;
        }

        LootTable lootTable = getLootTableSafe(level, resourceKey);
        if (lootTable == null) {
            // either warn or return — original code assumes loot table exists
            OctoLib.LOGGER.warn("loot table not found for {}", resourceKey);
            return;
        }

        LootTableAccessor accessor = (LootTableAccessor) lootTable;
        CriteriaTriggers.GENERATE_LOOT.trigger(player, resourceKey);

        LootParams.Builder baseBuilder = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(blockPos));
        baseBuilder.withLuck(player.getLuck()).withParameter(LootContextParams.THIS_ENTITY, player);

        // prepare container (handle Lootr compatibility)
        boolean isLootr = LootrCompat.COMPAT.isLootrBlockEntity(randomizable);
        Container container = isLootr ? LootrCompat.COMPAT.getEmptyInventory(randomizable, player) : randomizable;
        long lootTableSeed = isLootr ? player.getUUID().getLeastSignificantBits() + getLootTableSeed(randomizable) : getLootTableSeed(randomizable);
        if (!isLootr) {
            ((RandomizableContainerAccessor) randomizable).clavis$setLootTable(null);
        }

        Function<Long, LootContext> makeCtx = createLootContextFactory(baseBuilder, accessor);
        LootContext defaultContext = makeCtx.apply(lootTableSeed);
        RandomSource randomSource = defaultContext.getRandom();

        // build item list according to quality
        ObjectArrayList<ItemStack> mainList = new ObjectArrayList<>();
        try {
            mainList = buildMainItemList(accessor, makeCtx, defaultContext, lootTableSeed, quality, randomSource);
        } catch (NoSuchElementException e) {
            OctoLib.LOGGER.error("Failed to generate loot: {}", e.getMessage());
        }

        // get available slots and split/shuffle items for those slots
        List<Integer> availableSlots = accessor.invokeGetAvailableSlots(randomizable, randomSource);
        accessor.invokeShuffleAndSplitItems(mainList, availableSlots.size(), randomSource);

        if (container == null) {
            OctoLib.LOGGER.warn("container is null");
            return;
        }

        // populate container from the prepared mainList + availableSlots (last-in behavior preserved)
        populateContainerFromList(container, mainList, availableSlots);

        LootrCompat.COMPAT.performOpen(randomizable, player);
    }

    private static LootTable getLootTableSafe(ServerLevel level, ResourceLocation resourceKey) {
        try {
            LootTable lootTable = level.getServer().getLootData().getLootTable(resourceKey);
            return lootTable == LootTable.EMPTY ? null : lootTable;
        } catch (Exception e) {
            OctoLib.LOGGER.warn("error loading loot table {}: {}", resourceKey, e.getMessage());
            return null;
        }
    }

    private static Function<Long, LootContext> createLootContextFactory(LootParams.Builder baseBuilder, LootTableAccessor accessor) {
        return seedOffset -> new LootContext.Builder(baseBuilder.create(LootContextParamSets.CHEST)).withOptionalRandomSeed(seedOffset).create(accessor.getRandomSequence());
    }

    private static ObjectArrayList<ItemStack> buildMainItemList(LootTableAccessor accessor, Function<Long, LootContext> makeCtx, LootContext defaultContext, long lootTableSeed, float quality, RandomSource randomSource) {
        ObjectArrayList<ItemStack> mainList = new ObjectArrayList<>();

        if (quality >= 1f) {
            int fullCopies = (int) quality;
            float fraction = quality - fullCopies;

            for (int i = 0; i < fullCopies; i++) {
                long seed = lootTableSeed + i * SEED_STEP;
                LootContext fullCtx = makeCtx.apply(seed);
                mainList.addAll(accessor.invokeGetRandomItems(fullCtx));
            }

            if (fraction > 0f) {
                long seed = lootTableSeed + SEED_STEP * fullCopies;
                LootContext fracCtx = makeCtx.apply(seed);
                ObjectArrayList<ItemStack> fractionalItems = accessor.invokeGetRandomItems(fracCtx);
                LootUtils.shrinkStacks(fractionalItems, fraction, randomSource);
                mainList.addAll(fractionalItems);
            }
        } else { // quality < 1f (including <= 0)
            mainList.addAll(accessor.invokeGetRandomItems(defaultContext));
            LootUtils.shrinkStacks(mainList, quality, randomSource);
        }

        // --- merge stacks of the same item+components into aggregated counts ---
        ObjectArrayList<ItemStack> aggregated = new ObjectArrayList<>();
        for (ItemStack stack : mainList) {
            if (stack.isEmpty()) {
                continue;
            }

            boolean merged = false;
            for (ItemStack a : aggregated) {
                if (ItemStack.isSameItemSameTags(a, stack)) {
                    // combine counts
                    a.grow(stack.getCount());
                    merged = true;
                    break;
                }
            }

            if (!merged) {
                aggregated.add(stack.copy());
            }
        }

        // --- split aggregated totals into proper stacks respecting max stack size ---
        ObjectArrayList<ItemStack> finalList = new ObjectArrayList<>();
        for (ItemStack agg : aggregated) {
            int total = agg.getCount();
            int max = agg.getMaxStackSize();
            while (total > 0) {
                int take = Math.min(total, max);
                ItemStack piece = agg.copy();
                piece.setCount(take);
                finalList.add(piece);
                total -= take;
            }
        }

        return finalList;
    }

    private static void populateContainerFromList(Container container, ObjectArrayList<ItemStack> items, List<Integer> availableSlots) {
        // preserve original behavior: removeLast() for slot selection
        for (ItemStack itemStack : items) {
            if (availableSlots.isEmpty()) {
                return;
            }
            int slotIndex = availableSlots.remove(availableSlots.size() - 1);
            if (itemStack.isEmpty()) {
                container.setItem(slotIndex, ItemStack.EMPTY);
            } else {
                container.setItem(slotIndex, itemStack);
            }
        }
    }

    public static boolean isTreasureMapEntry(LootPoolEntryContainer entry) {
        if (entry instanceof LootItem lootItem) {
            LootPoolSingletonContainerAccessor containerAccessor = (LootPoolSingletonContainerAccessor) lootItem;
            return Arrays.stream(containerAccessor.getFunctions()).anyMatch(f -> {
                //OctoLib.LOGGER.error(f.getClass().getSimpleName());
                return f.getType().equals(LootItemFunctions.EXPLORATION_MAP) || f.getClass().getSimpleName().equals("ForgottenRuinsMapLootModifier");
            });
        }
        return false;
    }

    public static int getColorForDifficulty(float difficulty) {
        return difficulty < 0.33f ? 0xff33ff22 : difficulty < 0.66f ? 0xffffcc00 : 0xffff0011;
    }
}
