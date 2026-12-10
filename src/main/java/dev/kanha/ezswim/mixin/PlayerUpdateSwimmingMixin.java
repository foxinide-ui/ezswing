package dev.kanha.ezswim.mixin;

import dev.kanha.ezswim.EzSwimConfig;
import dev.kanha.ezswim.SwimState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public abstract class PlayerUpdateSwimmingMixin {

    /**
     * Vanilla decides:
     *   enter pose -> sprinting && eye submerged
     *   stay in pose -> sprinting && touching water
     * The second check is what pops you upright the instant your body clears the surface.
     * We replace the whole method with a version that tolerates a band above the water line.
     */
    @Inject(method = "updateSwimming", at = @At("HEAD"), cancellable = true)
    private void ezswim$holdPose(CallbackInfo ci) {
        PlayerEntity self = (PlayerEntity) (Object) this;
        SwimState st = SwimState.of(self);

        if (self.isSpectator() || self.hasVehicle() || self.isSleeping()) {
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
        boolean releaseHeld = EzSwimConfig.releaseOnSneak && self.isSneaking();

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
            boolean canEnter = band && (self.isSubmergedInWater() || self.isTouchingWater() || st.wasSwimming);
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
    private static boolean ezswim$inSurfaceBand(PlayerEntity player) {
        if (player.isTouchingWater() || player.isSubmergedInWater()) return true;

        World world = player.getEntityWorld();
        BlockPos feet = player.getBlockPos();
        int reach = EzSwimConfig.blocksAboveWater;

        for (int i = 0; i <= reach; i++) {
            if (world.getFluidState(feet.down(i)).isIn(FluidTags.WATER)) return true;
        }
        return false;
    }
}
