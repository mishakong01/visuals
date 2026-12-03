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
    public static final Map<Integer, UUID> entityIdToUuid = new ConcurrentHashMap<>();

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
            if (client.world != null && client.player != null) {
                for (PlayerEntity p : client.world.getPlayers()) {
                    if (p != client.player) {
                        entityIdToUuid.put(p.getId(), p.getUuid());
                    }
                }
            }
        });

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

            // 1. Показ FPS
            String fpsText = "FPS: " + client.getCurrentFps();
            drawContext.drawTextWithShadow(client.textRenderer, fpsText, 10, 10, 0xFFFFFFFF);

            // 2. Проверка статуса щита (сбит ли у тебя или у противника)
            boolean isBroken = client.player.getItemCooldownManager().isCoolingDown(Items.SHIELD);
            for (PlayerEntity p : client.world.getPlayers()) {
                if (p != client.player) {
                    long cdEnd = enemyShieldCooldowns.getOrDefault(p.getUuid(), 0L);
                    if (cdEnd > System.currentTimeMillis()) {
                        isBroken = true;
                        break;
                    }
                }
            }

            // 3. Отрисовка надписи под FPS: Зеленый = сбит, Красный = не сбит
            if (isBroken) {
                drawContext.drawTextWithShadow(client.textRenderer, "ЩИТ: СБИТ", 10, 22, 0xFF00FF00);
            } else {
                drawContext.drawTextWithShadow(client.textRenderer, "ЩИТ: НЕ СБИТ", 10, 22, 0xFFFF0000);
            }
        });
    }
}
