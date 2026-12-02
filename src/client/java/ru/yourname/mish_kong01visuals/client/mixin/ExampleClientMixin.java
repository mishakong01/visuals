package ru.yourname.mish_kong01visuals.client.mixin;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.yourname.mish_kong01visuals.client.ViewModelScreen;

@Mixin(HeldItemRenderer.class)
public class ExampleClientMixin {
 @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
 private void onRenderFirstPersonItem(
   AbstractClientPlayerEntity player,
   float tickProgress,
   float pitch,
   Hand hand,
   float swingProgress,
   ItemStack item,
   float equipProgress,
   MatrixStack matrices,
   OrderedRenderCommandQueue queue,
   int light,
   CallbackInfo ci
 ) {
  if (!ViewModelScreen.enabled) {
   return;
  }
  float side = (hand == Hand.MAIN_HAND) ? 1.0f : -1.0f;
  matrices.translate(ViewModelScreen.offsetX * side, ViewModelScreen.offsetY, ViewModelScreen.offsetZ);
  matrices.scale(ViewModelScreen.scale, ViewModelScreen.scale, ViewModelScreen.scale);
 }
}
