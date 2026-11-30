package it.hurts.shatterbyte.clavis.common.mixin;

import it.hurts.shatterbyte.clavis.common.octolib.client.screen.widget.Child;
import it.hurts.shatterbyte.clavis.common.octolib.client.screen.widget.HasRenderMatrix;
import it.hurts.shatterbyte.clavis.common.octolib.util.RenderUtils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Backport of OctoLib 0.6.x {@code AbstractWidgetMixin}, rewritten without MixinExtras.
 * <p>
 * Widgets implementing {@link Child} are positioned relative to their parent, and when the parent
 * implements {@link HasRenderMatrix} the mouse position is transformed into the parent's render space.
 */
@Mixin(AbstractWidget.class)
public abstract class OctoAbstractWidgetMixin {
    @Shadow protected boolean isHovered;
    @Shadow public boolean active;
    @Shadow public boolean visible;
    @Shadow protected int width;
    @Shadow protected int height;

    @Shadow public abstract boolean isMouseOver(double mouseX, double mouseY);
    @Shadow public abstract int getX();
    @Shadow public abstract int getY();

    @Inject(method = "clicked", at = @At("RETURN"), cancellable = true)
    private void clavis$childClicked(double mouseX, double mouseY, CallbackInfoReturnable<Boolean> cir) {
        if (this instanceof Child<?>) {
            cir.setReturnValue(this.isMouseOver(mouseX, mouseY));
        }
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/AbstractWidget;renderWidget(Lnet/minecraft/client/gui/GuiGraphics;IIF)V"))
    private void clavis$childHovered(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (this instanceof Child<?>) {
            this.isHovered = this.isMouseOver(mouseX, mouseY);
        }
    }

    @Inject(method = "isMouseOver", at = @At("HEAD"), cancellable = true)
    private void clavis$childMouseOver(double mouseX, double mouseY, CallbackInfoReturnable<Boolean> cir) {
        if (!(this instanceof Child<?> child)) {
            return;
        }

        if (child.getParent() instanceof HasRenderMatrix has && has.getMatrix() != null) {
            Vec2 transformed = RenderUtils.toScreenCoords(has.getMatrix(), mouseX, mouseY);
            mouseX = transformed.x;
            mouseY = transformed.y;
        }

        int x = this.getX();
        int y = this.getY();
        cir.setReturnValue(this.active && this.visible
                && mouseX >= x && mouseY >= y
                && mouseX < x + this.width && mouseY < y + this.height);
    }

    @Inject(method = "getX", at = @At("HEAD"), cancellable = true)
    private void clavis$childGlobalX(CallbackInfoReturnable<Integer> cir) {
        if (this instanceof Child<?> child) {
            cir.setReturnValue(child.getPosition().x);
        }
    }

    @Inject(method = "getY", at = @At("HEAD"), cancellable = true)
    private void clavis$childGlobalY(CallbackInfoReturnable<Integer> cir) {
        if (this instanceof Child<?> child) {
            cir.setReturnValue(child.getPosition().y);
        }
    }
}
