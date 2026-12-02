package ru.yourname.mish_kong01visuals.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class Misha_kong01visualsClient implements ClientModInitializer {
 private static KeyBinding openMenuKey;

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
   if (client.player == null || client.options.hudHidden) {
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

   // 2. Щит-статус
   if (!ViewModelScreen.shieldStatusEnabled) {
    return;
   }

   ItemStack shield = ItemStack.EMPTY;
   if (client.player.getOffHandStack().isOf(Items.SHIELD)) {
    shield = client.player.getOffHandStack();
   } else if (client.player.getMainHandStack().isOf(Items.SHIELD)) {
    shield = client.player.getMainHandStack();
   }

   if (shield.isEmpty()) {
    return;
   }

   int sy = y + 20;
   String shieldText;
   int accentColor;
   float progress = 1.0f;

   if (client.player.getItemCooldownManager().isCoolingDown(shield)) {
    float cd = client.player.getItemCooldownManager().getCooldownProgress(shield, 0.0f);
    progress = 1.0f - cd;
    int percent = (int) (progress * 100);
    shieldText = "Щит: КД " + percent + "%";
    accentColor = 0xFFFF4C4C; // Красный
   } else if (client.player.isBlocking()) {
    shieldText = "Щит: ПОДНЯТ";
    accentColor = 0xFF38BDF8; // Голубой
   } else {
    shieldText = "Щит: ГОТОВ";
    accentColor = 0xFF4ADE80; // Зелёный
   }

   int sWidth = client.textRenderer.getWidth(shieldText) + 12;
   drawContext.fill(x, sy, x + sWidth, sy + height, 0x90101018);
   drawContext.fill(x, sy, x + (int) (sWidth * progress), sy + 2, accentColor);
   drawContext.drawTextWithShadow(client.textRenderer, shieldText, x + 6, sy + 4, 0xFFFFFFFF);
  });
 }
}
