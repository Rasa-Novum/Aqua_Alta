package net.rasanovum.aquaalta.mixin;

import net.minecraft.tags.FluidTags;
import net.rasanovum.aquaalta.config.AquaAltaConfig;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.Vec3;
import net.rasanovum.aquaalta.compat.BoatCompatibility;
import net.rasanovum.rosetta.util.RegistryCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class PlayerOceanTickMixin extends LivingEntity {

    @Unique private int oceanSwimTicks = 0;

    protected PlayerOceanTickMixin(EntityType<? extends LivingEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void handlePlayerOceanFatigue(CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;

        if (player.isCreative() || player.isSpectator() || BoatCompatibility.isProtectedPassenger(player)) {
            this.oceanSwimTicks = 0;
            return;
        }

        Holder<Biome> biomeHolder = player.level().getBiome(player.blockPosition());
        String currentBiomeId = biomeHolder.unwrapKey()
                .map(key -> RegistryCompat.keyLocation(key).toString())
                .orElse("UNKNOWN");
        boolean isTouchingWaterBlock = player.level().getFluidState(player.blockPosition()).is(FluidTags.WATER)
                || player.level().getFluidState(player.blockPosition().above()).is(FluidTags.WATER)
                || player.isInWater();

        if (AquaAltaConfig.deepOceanBiomes.contains(currentBiomeId) && isTouchingWaterBlock) {
            this.oceanSwimTicks++;

            if (this.oceanSwimTicks > AquaAltaConfig.ticksBeforeSinking) {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2, true, false));
                Vec3 velocity = player.getDeltaMovement();
                if (velocity.y > 0.0) {
                    player.setDeltaMovement(velocity.x, 0.0, velocity.z);
                    player.hurtMarked = true;
                }

                if (player.level().getFluidState(player.blockPosition().above()).is(FluidTags.WATER)) {
                    player.setDeltaMovement(velocity.x, -0.05, velocity.z);
                    player.hurtMarked = true;
                }
            }
        } else {
            this.oceanSwimTicks = 0;
        }
    }
}
