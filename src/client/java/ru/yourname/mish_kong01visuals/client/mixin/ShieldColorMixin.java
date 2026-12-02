package ru.yourname.mish_kong01visuals.client.mixin;

import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.PlayerHeldItemFeatureRenderer;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Arm;
import net.minecraft.util.math.ColorHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import ru.yourname.mish_kong01visuals.client.Misha_kong01visualsClient;

import java.util.UUID;

@Mixin(PlayerHeldItemFeatureRenderer.class)
public class ShieldColorMixin {

    @ModifyVariable(method = "renderItem", at = @At("HEAD"), argsOnly = true)
    private VertexConsumerProvider modifyShieldColor(VertexConsumerProvider original, PlayerEntityRenderState state, ItemRenderState itemState, ItemStack stack, Arm arm, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        if (stack.isOf(Items.SHIELD) && state.id != 0) {
            UUID uuid = Misha_kong01visualsClient.entityIdToUuid.get(state.id);
            if (uuid != null) {
                long cdEnd = Misha_kong01visualsClient.enemyShieldCooldowns.getOrDefault(uuid, 0L);
                boolean isBroken = cdEnd > System.currentTimeMillis();
                int r = isBroken ? 255 : 60;
                int g = isBroken ? 60 : 255;
                int b = 60;

                return layer -> new TintedVertexConsumer(original.getBuffer(layer), r, g, b);
            }
        }
        return original;
    }

    @Unique
    private static class TintedVertexConsumer implements VertexConsumer {
        private final VertexConsumer delegate;
        private final int r, g, b;

        public TintedVertexConsumer(VertexConsumer delegate, int r, int g, int b) {
            this.delegate = delegate;
            this.r = r;
            this.g = g;
            this.b = b;
        }

        @Override
        public VertexConsumer vertex(float x, float y, float z) {
            return delegate.vertex(x, y, z);
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            return delegate.color((red * r) / 255, (green * g) / 255, (blue * b) / 255, alpha);
        }

        @Override
        public VertexConsumer color(int argb) {
            int a = ColorHelper.getAlpha(argb);
            int red = ColorHelper.getRed(argb);
            int green = ColorHelper.getGreen(argb);
            int blue = ColorHelper.getBlue(argb);
            return color(red, green, blue, a);
        }

        @Override
        public VertexConsumer texture(float u, float v) {
            return delegate.texture(u, v);
        }

        @Override
        public VertexConsumer overlay(int u, int v) {
            return delegate.overlay(u, v);
        }

        @Override
        public VertexConsumer light(int u, int v) {
            return delegate.light(u, v);
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            return delegate.normal(x, y, z);
        }

        @Override
        public VertexConsumer lineWidth(float width) {
            return delegate.lineWidth(width);
        }
    }
}
