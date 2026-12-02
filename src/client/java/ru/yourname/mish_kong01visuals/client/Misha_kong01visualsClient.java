package ru.yourname.mish_kong01visuals.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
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

   String text = "Visuals | FPS: " + client.getCurrentFps();
   int x = 10;
   int y = 135;
   int width = client.textRenderer.getWidth(text) + 12;
   int height = 16;

   drawContext.fill(x, y, x + width, y + height, 0x90101018);
   drawContext.fill(x, y, x + width, y + 2, 0xFF7B68EE);
   drawContext.drawTextWithShadow(client.textRenderer, text, x + 6, y + 4, 0xFFFFFFFF);
  });
 }
}
