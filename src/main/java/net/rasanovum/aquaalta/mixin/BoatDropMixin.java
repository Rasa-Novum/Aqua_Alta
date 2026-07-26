package net.rasanovum.aquaalta.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.vehicle.Boat;
/*? if >=1.21 {*/
import net.minecraft.world.entity.vehicle.VehicleEntity;
/*?}*/
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

/*? if <1.21 {*/
/*@Mixin(Boat.class)
*//*?} else {*/
@Mixin(VehicleEntity.class)
/*?}*/
public abstract class BoatDropMixin {

    /*? if <1.21 {*/
    /*@Inject(method = "destroy", at = @At("HEAD"), cancellable = true)
    *//*?} else {*/
    @Inject(method = "destroy(Lnet/minecraft/world/damagesource/DamageSource;)V", at = @At("HEAD"), cancellable = true)
    /*?}*/
    private void overrideBoatDestroyDrops(DamageSource damageSource, CallbackInfo ci) {
        if (!((Object) this instanceof Boat boat)) {
            return;
        }

        if (!boat.level().isClientSide()) {
            if (!boat.level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
                boat.discard();
                ci.cancel();
                return;
            }

            ItemStack boatItem = new ItemStack(boat.getDropItem());

            Optional<CraftingRecipe> recipeOpt = boat.level().getRecipeManager()
                    .getAllRecipesFor(RecipeType.CRAFTING).stream()
                    /*? if >=1.21 {*/
                    .map(holder -> holder.value())
                    /*?}*/
                    .filter(recipe -> recipe.getResultItem(boat.level().registryAccess()).getItem() == boatItem.getItem())
                    .findFirst();

            if (recipeOpt.isPresent()) {
                CraftingRecipe recipe = recipeOpt.get();

                for (Ingredient ingredient : recipe.getIngredients()) {
                    if (!ingredient.isEmpty()) {
                        ItemStack ingredientDrop = ingredient.getItems()[0].copy();

                        boat.spawnAtLocation(ingredientDrop);
                    }
                }

                boat.discard();
                ci.cancel();
            }
        }
    }
}
