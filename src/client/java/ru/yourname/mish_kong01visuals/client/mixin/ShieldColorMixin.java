package ru.yourname.mish_kong01visuals.client.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.item.model.special.ShieldModelRenderer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.yourname.mish_kong01visuals.client.Misha_kong01visualsClient;

import java.util.UUID;

@Mixin(ShieldModelRenderer.class)
public class ShieldColorMixin {

    @Inject(method = "render", at = @At("HEAD"))
    private void onRenderShieldHead(CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;

        // Проверяем, сбит ли твой щит
        boolean myShieldBroken = mc.player.getItemCooldownManager().isCoolingDown(Items.SHIELD);

        // Проверяем, сбит ли щит у ближайшего противника
        boolean enemyShieldBroken = false;
        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p != mc.player) {
                UUID uuid = p.getUuid();
                long cdEnd = Misha_kong01visualsClient.enemyShieldCooldowns.getOrDefault(uuid, 0L);
                if (cdEnd > System.currentTimeMillis()) {
                    enemyShieldBroken = true;
                    break;
                }
            }
        }

        if (myShieldBroken || enemyShieldBroken) {
            // Щит сбит -> ЗЕЛЕНЫЙ цвет
            RenderSystem.setShaderColor(0.2f, 1.0f, 0.2f, 1.0f);
        } else {
            // Щит НЕ сбит -> КРАСНЫЙ цвет
            RenderSystem.setShaderColor(1.0f, 0.2f, 0.2f, 1.0f);
        }
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void onRenderShieldReturn(CallbackInfo ci) {
        // Обязательно возвращаем стандартный цвет, чтобы не было черного экрана
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
    }
}
