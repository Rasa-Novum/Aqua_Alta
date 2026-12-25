package net.rasanovum.aquaalta.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.Level;
import net.rasanovum.aquaalta.compat.BoatCompatibility;
import net.rasanovum.aquaalta.compat.BoatSinkingHandler;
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
        if (!this.level().isClientSide() && !BoatCompatibility.isSmallShipsBoat(this)) {
            this.sinkingCounter = BoatSinkingHandler.tick(this, this.sinkingCounter);
        }
    }
}
