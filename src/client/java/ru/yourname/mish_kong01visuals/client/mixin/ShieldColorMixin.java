package ru.yourname.mish_kong01visuals.client.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.PlayerHeldItemFeatureRenderer;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.yourname.mish_kong01visuals.client.Misha_kong01visualsClient;

import java.util.UUID;

@Mixin(PlayerHeldItemFeatureRenderer.class)
public class ShieldColorMixin {

    @Inject(method = "renderItem", at = @At("HEAD"))
    private void onRenderItemHead(PlayerEntityRenderState state, ItemRenderState itemState, ItemStack stack, Arm arm, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        if (stack.isOf(Items.SHIELD) && state.id != 0) {
            UUID uuid = Misha_kong01visualsClient.entityIdToUuid.get(state.id);
            if (uuid != null) {
                long cdEnd = Misha_kong01visualsClient.enemyShieldCooldowns.getOrDefault(uuid, 0L);
                if (cdEnd > System.currentTimeMillis()) {
                    RenderSystem.setShaderColor(1.0f, 0.25f, 0.25f, 1.0f);
                } else {
                    RenderSystem.setShaderColor(0.25f, 1.0f, 0.25f, 1.0f);
                }
            }
        }
    }

    @Inject(method = "renderItem", at = @At("RETURN"))
    private void onRenderItemReturn(PlayerEntityRenderState state, ItemRenderState itemState, ItemStack stack, Arm arm, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        if (stack.isOf(Items.SHIELD)) {
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        }
    }
}
