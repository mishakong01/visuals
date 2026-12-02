package ru.yourname.mish_kong01visuals.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.yourname.mish_kong01visuals.client.Misha_kong01visualsClient;

@Mixin(LivingEntity.class)
public class PlayerShieldMixin {

    @Inject(method = "handleStatus", at = @At("HEAD"))
    private void onHandleStatus(byte status, CallbackInfo ci) {
        if (status == 30 && (Object) this instanceof PlayerEntity target) {
            if (target != MinecraftClient.getInstance().player) {
                Misha_kong01visualsClient.onEnemyShieldBroken(target);
            }
        }
    }
}
