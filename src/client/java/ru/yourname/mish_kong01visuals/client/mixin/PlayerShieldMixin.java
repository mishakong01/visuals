package ru.yourname.mish_kong01visuals.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.EntityStatuses;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.yourname.mish_kong01visuals.client.Misha_kong01visualsClient;

@Mixin(PlayerEntity.class)
public class PlayerShieldMixin {
 @Inject(method = "handleStatus", at = @At("HEAD"))
 private void onHandleStatus(byte status, CallbackInfo ci) {
  if (status == EntityStatuses.BREAK_SHIELD) {
   PlayerEntity self = (PlayerEntity) (Object) this;
   if (self != MinecraftClient.getInstance().player) {
    Misha_kong01visualsClient.onEnemyShieldBroken(self);
   }
  }
 }
}
