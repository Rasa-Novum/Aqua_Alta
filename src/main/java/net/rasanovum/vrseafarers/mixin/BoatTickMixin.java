package net.rasanovum.vrseafarers.mixin;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.Vec3;
import net.rasanovum.vrseafarers.config.ViaRomanaSeafarersConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Boat.class)
public abstract class BoatTickMixin extends Entity {

    @Unique private int sinkingCounter = 0;

    public BoatTickMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void forceOceanSinking(CallbackInfo ci) {
        if (!this.level().isClientSide()) {
            Boat boat = (Boat) (Object) this;

            if (boat.getFirstPassenger() == null) {
                this.sinkingCounter = 0;
                return;
            }

            ResourceLocation boatId = BuiltInRegistries.ENTITY_TYPE.getKey(this.getType());
            Holder<Biome> biomeHolder = this.level().getBiome(this.blockPosition());
            String currentBiomeId = biomeHolder.unwrapKey().map(key -> key.location().toString()).orElse("UNKNOWN");

            if (ViaRomanaSeafarersConfig.deepOceanBiomes.contains(currentBiomeId)) {
                if (ViaRomanaSeafarersConfig.tierTwoBoats.contains(boatId.toString())) {
                    this.sinkingCounter = 0;
                    return;
                }

                this.sinkingCounter++;

                if (this.sinkingCounter > ViaRomanaSeafarersConfig.ticksBeforeSinking) {
                    Vec3 velocity = this.getDeltaMovement();
                    this.setDeltaMovement(velocity.x, -0.25, velocity.z);
                    this.hurtMarked = true;
                }
            } else {
                this.sinkingCounter = 0;
            }
        }
    }
}