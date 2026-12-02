package ru.yourname.mish_kong01visuals.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class Misha_kong01visualsClient implements ClientModInitializer {
 private static KeyBinding openMenuKey;
 public static final Map<UUID, Long> enemyShieldCooldowns = new ConcurrentHashMap<>();

 public static void onEnemyShieldBroken(PlayerEntity target) {
  // 5 секунд (5000 мс) КД после пробития щита топором
  enemyShieldCooldowns.put(target.getUuid(), System.currentTimeMillis() + 5000L);
 }

 @Override
 public void onInitializeClient() {
  KeyBinding.Category visualsCategory = KeyBinding.Category.create(Identifier.of("misha_kong01visuals", "visuals"));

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

  HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
   MinecraftClient client = MinecraftClient.getInstance();
   if (client.player == null || client.world == null || client.options.hudHidden) {
    return;
   }

   // 1. Панель FPS
   String text = "Visuals | FPS: " + client.getCurrentFps();
   int x = 10;
   int y = 135;
   int width = client.textRenderer.getWidth(text) + 12;
   int height = 16;

   drawContext.fill(x, y, x + width, y + height, 0x90101018);
   drawContext.fill(x, y, x + width, y + 2, 0xFF7B68EE);
   drawContext.drawTextWithShadow(client.textRenderer, text, x + 6, y + 4, 0xFFFFFFFF);

   // 2. Щит-статус противников (Красный = сбит, Зелёный = не сбит)
   if (!ViewModelScreen.shieldStatusEnabled) {
    return;
   }

   int currentY = y + 20;
   long now = System.currentTimeMillis();

   for (PlayerEntity enemy : client.world.getPlayers()) {
    if (enemy == client.player) {
     continue;
    }

    // Проверяем, есть ли у противника щит в руках или активное КД сбития
    boolean hasShield = enemy.getMainHandStack().isOf(Items.SHIELD) || enemy.getOffHandStack().isOf(Items.SHIELD);
    Long endTime = enemyShieldCooldowns.get(enemy.getUuid());
    boolean isBroken = endTime != null && endTime > now;

    if (!hasShield && !isBroken) {
     continue;
    }

    String name = enemy.getName().getString();
    String statusText;
    int barColor;
    int textColor;
    float progress;

    if (isBroken) {
     long remaining = endTime - now;
     float sec = remaining / 1000.0f;
     progress = remaining / 5000.0f;
     statusText = String.format("%s | Щит: СБИТ (%.1fс)", name, sec);
     barColor = 0xFFFF3B3B;  // Ярко-красная полоска
     textColor = 0xFFFF6B6B; // Красный оттенок текста
    } else {
     enemyShieldCooldowns.remove(enemy.getUuid());
     progress = 1.0f;
     statusText = name + " | Щит: ГОТОВ";
     barColor = 0xFF22C55E;  // Ярко-зелёная полоска
     textColor = 0xFF86EFAC; // Зелёный оттенок текста
    }

    int eWidth = client.textRenderer.getWidth(statusText) + 12;
    drawContext.fill(x, currentY, x + eWidth, currentY + height, 0x90101018);
    drawContext.fill(x, currentY, x + (int) (eWidth * progress), currentY + 2, barColor);
    drawContext.drawTextWithShadow(client.textRenderer, statusText, x + 6, currentY + 4, textColor);
    currentY += 20;
   }
  });
 }
}
