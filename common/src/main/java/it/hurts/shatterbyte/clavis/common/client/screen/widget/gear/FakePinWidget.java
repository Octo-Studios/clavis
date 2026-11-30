package it.hurts.shatterbyte.clavis.common.client.screen.widget.gear;

import it.hurts.shatterbyte.clavis.common.octolib.client.animation.Tween;
import it.hurts.shatterbyte.clavis.common.octolib.client.animation.easing.EaseType;
import it.hurts.shatterbyte.clavis.common.octolib.client.animation.easing.TransitionType;
import it.hurts.shatterbyte.clavis.common.octolib.util.OctoColor;
import it.hurts.shatterbyte.clavis.common.client.screen.widget.RotatingParent;
import lombok.Setter;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

public class FakePinWidget extends LockPinWidget {
    Tween fakeTween = Tween.create();
    @Setter
    OctoColor pinColor = OctoColor.WHITE;
    public int value = Integer.MIN_VALUE;

    public FakePinWidget(int x, int y) {
        super(x, y);
    }

    @Override
    public boolean activate() {
        if (this.parent.getParent() instanceof GearMechanismWidget gear) {
            gear.deactivateAllPins();
        }
        return true;
    }

    // A pin is ~18 degrees wide at its inner end, so keep the fake one at least this far from any other pin
    private static final float MIN_CLEARANCE_DEGREES = 20f;

    public void moveToRandomPosition(GearMechanismWidget gear) {
        List<Integer> freeSpots = gear.getFreeSpots();
        if (freeSpots.isEmpty()) {
            return;
        }

        float spotAngle = 360f / gear.getMaxSpots();

        // Real pins are jittered off their slot, so a free slot can still sit right next to one.
        // Prefer free slots with enough clearance; if there are none, take the roomiest one.
        List<Integer> clearSpots = new ArrayList<>();
        int roomiestSpot = freeSpots.get(0);
        float roomiestClearance = -1f;

        for (int spot : freeSpots) {
            float clearance = this.getClearance(gear, spot * spotAngle);

            if (clearance >= MIN_CLEARANCE_DEGREES) {
                clearSpots.add(spot);
            }

            if (clearance > roomiestClearance) {
                roomiestClearance = clearance;
                roomiestSpot = spot;
            }
        }

        int newValue = clearSpots.isEmpty() ? roomiestSpot : clearSpots.get(gear.getRandom().nextInt(0, clearSpots.size()));
        if (this.getParent() != null) {
            this.getParent().setRot(newValue * (360f / gear.getMaxSpots()));
            // The fake pin teleports, so skip interpolation. Otherwise it renders between its old angle
            // (0 when first created) and the new one, flickering over the real pins.
            this.getParent().capturePreviousRot();
        }

        if (value >= 0) {
            gear.getFreeSpots().add(value);
        }

        this.value = newValue;
        gear.getFreeSpots().remove(Integer.valueOf(newValue));
    }

    /**
     * Smallest angular distance (degrees) from {@code angle} to any other pin on the gear.
     */
    private float getClearance(GearMechanismWidget gear, float angle) {
        float clearance = 360f;

        for (RotatingParent<LockPinWidget, GearMechanismWidget> rotating : gear.children()) {
            if (rotating == this.getParent()) {
                continue;
            }

            float diff = Math.abs(Mth.wrapDegrees(rotating.getRot() - angle));
            clearance = Math.min(clearance, diff);
        }

        return clearance;
    }

    @Override
    protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void disappear() {
        fakeTween.kill();
        super.disappear();
    }

    public void letThemKnow() {
        if (this.parent.getParent() instanceof GearMechanismWidget gear && !gear.playing) {
            return;
        }

        fakeTween.kill();
        fakeTween = Tween.create();
        fakeTween.tweenMethod(this::setYScale, 0.93f, 1f, 0.75d).setTransitionType(TransitionType.ELASTIC).setEaseType(EaseType.EASE_OUT);
        fakeTween.start();
    }
}
