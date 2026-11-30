package it.hurts.shatterbyte.clavis.common.registry;

import it.hurts.shatterbyte.clavis.common.Clavis;
import it.hurts.shatterbyte.clavis.common.data.ValueModifier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.HashMap;
import java.util.Map;

public class ValueModifierRegistry {
    public static final Map<ResourceLocation, ValueModifier> MODIFIERS = new HashMap<>();

    public static final ValueModifier ENCHANTMENT = createModifier(Clavis.path("enchantment"), itemStack -> {
        Map<Enchantment, Integer> enchantments = EnchantmentHelper.getEnchantments(itemStack);
        double perEnchantmentLevel = Clavis.CONFIG.getModifiers().getPerEnchantmentLevel();

        if (enchantments.isEmpty()) {
            return 1d;
        }

        double multiplier = 1d;

        for (int level : enchantments.values()) {
            multiplier += level * perEnchantmentLevel;
        }

        return multiplier;
    });

    public static final ValueModifier MAX_STACK = createModifier(Clavis.path("max_stack"), itemStack -> {
        // reward low-stack-size items with a value boost
        int maxStack = itemStack.getMaxStackSize();
        if (maxStack <= 16) {
            return Clavis.CONFIG.getModifiers().getLowStackSize();
        } else if (maxStack <= 64) {
            return 1d;
        }
        return 1d;
    });

    public static final ValueModifier RARITY = createModifier(Clavis.path("rarity"), itemStack -> {
        Rarity rarity = itemStack.getRarity();
        return Clavis.CONFIG.getModifiers().getRarity().getOrDefault(rarity, 1.0);
    });

    public static final ValueModifier CURIOS = createModifier(Clavis.path("curios"), itemStack -> {
        if (itemStack.getTags().anyMatch(itemTagKey -> itemTagKey.location().getNamespace().equals("curios") || itemTagKey.location().getNamespace().equals("trinkets"))) {
            return Clavis.CONFIG.getModifiers().getIsCuriosOrTrinkets();
        }
        return 1d;
    });

    public static ValueModifier createModifier(ResourceLocation resourceLocation, ValueModifier modifier) {
        MODIFIERS.put(resourceLocation, modifier);
        return modifier;
    }
}
