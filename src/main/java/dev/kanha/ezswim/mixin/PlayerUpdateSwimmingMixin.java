package dev.kanha.ezswim.mixin;

import dev.kanha.ezswim.EzSwimConfig;
import dev.kanha.ezswim.SwimState;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerUpdateSwimmingMixin {

    /**
     * Vanilla decides:
     *   enter pose -> sprinting && eye under water
     *   stay in pose -> sprinting && touching water
     * The second check is what pops you upright the instant your body clears the surface.
     * We replace the whole method with a version that tolerates a band above the water line.
     */
    @Inject(method = "updateSwimming", at = @At("HEAD"), cancellable = true)
    private void ezswim$holdPose(CallbackInfo ci) {
        Player self = (Player) (Object) this;
        SwimState st = SwimState.of(self);

        if (self.isSpectator() || self.isPassenger() || self.isSleeping()) {
            st.reset();
            return; // let vanilla handle it
        }

        boolean band = ezswim$inSurfaceBand(self);

        if (!band) {
            st.outOfWaterTicks++;
            if (st.outOfWaterTicks > EzSwimConfig.exitGraceTicks) {
                if (self.isSwimming()) self.setSwimming(false);
                st.reset();
                return; // fully dry: vanilla takes over again
            }
        } else {
            st.outOfWaterTicks = 0;
        }

        boolean sprinting = self.isSprinting();
        boolean releaseHeld = EzSwimConfig.releaseOnSneak && self.isShiftKeyDown();

        if (self.isSwimming()) {
            if (band && sprinting && !releaseHeld) {
                self.setSwimming(true);
                st.graceTicks = EzSwimConfig.stickyTicks;
            } else if (band && st.graceTicks > 0) {
                st.graceTicks--;
                self.setSwimming(true);   // surviving a sprint reset (wall bump, hunger, hit)
            } else {
                self.setSwimming(false);
            }
        } else {
            boolean canEnter = band && (self.isUnderWater() || self.isInWater() || st.wasSwimming);
            if (canEnter && sprinting && !releaseHeld) {
                self.setSwimming(true);
                st.graceTicks = EzSwimConfig.stickyTicks;
            }
        }

        st.wasSwimming = self.isSwimming();
        ci.cancel();
    }

    /**
     * True while the player is in the water column itself, or up to N blocks above
     * a water block. That tolerance is the whole trick: eye clears the surface,
     * feet still "belong" to the water, pose survives.
     */
    private static boolean ezswim$inSurfaceBand(Player player) {
        if (player.isInWater() || player.isUnderWater()) return true;

        Level level = player.level();
        BlockPos feet = player.blockPosition();
        int reach = EzSwimConfig.blocksAboveWater;

        for (int i = 0; i <= reach; i++) {
            if (level.getFluidState(feet.below(i)).is(FluidTags.WATER)) return true;
        }
        return false;
    }
}
