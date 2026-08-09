package com.illusivesoulworks.diet.mixin;

import com.illusivesoulworks.diet.common.util.PlayerSensitive;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public class DietMixinPlayer {
    @Shadow
    protected FoodData foodData;

    @Inject(at = @At("RETURN"), method = "<init>*")
    public void diet$constructPlayer(CallbackInfo ci) {
        ((PlayerSensitive) this.foodData).setPlayer((Player) (Object) this);
    }
}
