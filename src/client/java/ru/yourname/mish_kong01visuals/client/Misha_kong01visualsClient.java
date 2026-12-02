package ru.yourname.mish_kong01visuals.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class Misha_kong01visualsClient implements ClientModInitializer {
    private static KeyBinding openMenuKey;
    public static final Map<UUID, Long> enemyShieldCooldowns = new ConcurrentHashMap<>();

    public static void onEnemyShieldBroken(PlayerEntity target) {
        enemyShieldCooldowns.put(target.getUuid(), System.currentTimeMillis() + 5000L);
    }

    @Override
    public void onInitializeClient() {
        KeyBinding.Category visualsCategory = KeyBinding.Category.create(Identifier.of("mish_kong01visuals", "visuals"));

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Открыть меню визуалов",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                visualsCategory
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                client.setScreen(new ViewModelScreen());
            }
        });

        // Срабатывает мгновенно, когда вы бьете топором по поднятому щиту врага
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (entity instanceof PlayerEntity target) {
                if (player.getMainHandStack().isIn(ItemTags.AXES) && target.isBlocking()) {
                    onEnemyShieldBroken(target);
                }
            }
            return ActionResult.PASS;
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.world == null) return;

            // Отрисовка FPS
            String fpsText = "FPS: " + client.getCurrentFps();
            drawContext.drawTextWithShadow(client.textRenderer, fpsText, 10, 10, 0xFFFFFFFF);

            // Статус щита ближайшего противника (в радиусе 15 блоков)
            PlayerEntity target = client.world.getClosestPlayer(client.player, 15.0);
            if (target != null && (target.getMainHandStack().isOf(Items.SHIELD) || target.getOffHandStack().isOf(Items.SHIELD))) {
                int x = client.getWindow().getScaledWidth() / 2 + 12;
                int y = client.getWindow().getScaledHeight() / 2 - 4;

                long cdEnd = enemyShieldCooldowns.getOrDefault(target.getUuid(), 0L);
                long timeLeft = cdEnd - System.currentTimeMillis();

                if (timeLeft > 0) {
                    String text = String.format("СБИТ (%.1fs)", timeLeft / 1000.0);
                    drawContext.drawTextWithShadow(client.textRenderer, text, x, y, 0xFFFF5555);
                } else {
                    drawContext.drawTextWithShadow(client.textRenderer, "НЕ СБИТ", x, y, 0xFF55FF55);
                }
            }
        });
    }
}
