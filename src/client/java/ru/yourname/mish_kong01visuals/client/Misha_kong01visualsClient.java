package ru.yourname.mish_kong01visuals.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;

public class Misha_kong01visualsClient implements ClientModInitializer {
(@Override)
 public void onInitializeClient() {
  HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
   MinecraftClient client = MinecraftClient.getInstance();
   if (client.player == null || client.options.hudHidden) {
    return;
   }

   String text = "Visuals | FPS: " + client.getCurrentFps();
   int x = 10;
   int y = 10;
   int width = client.textRenderer.getWidth(text) + 12;
   int height = 16;

   // Полупрозрачный тёмный фон
   drawContext.fill(x, y, x + width, y + height, 0x90101018);
   // Акцентная полоска сверху
   drawContext.fill(x, y, x + width, y + 2, 0xFF7B68EE);
   // Текст с тенью
   drawContext.drawTextWithShadow(client.textRenderer, text, x + 6, y + 4, 0xFFFFFFFF);
  });
 }
}
