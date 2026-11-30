package it.hurts.shatterbyte.clavis.common.mixin;

import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Backport of OctoLib 0.6.x {@code AbstractWidgetAccessor}: the raw (local) widget position.
 */
@Mixin(AbstractWidget.class)
public interface OctoAbstractWidgetAccessor {
    @Accessor("x")
    int getLocalX();

    @Accessor("y")
    int getLocalY();
}
