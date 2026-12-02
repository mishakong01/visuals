package ru.yourname.mish_kong01visuals.client;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class ViewModelScreen extends Screen {
 public static boolean enabled = true;
 public static boolean shieldStatusEnabled = true;
 public static float scale = 0.75f;
 public static float offsetX = 0.08f;
 public static float offsetY = -0.06f;
 public static float offsetZ = -0.05f;

 public ViewModelScreen() {
  super(Text.literal("Меню визуалов"));
 }

 @Override
 protected void init() {
  int centerX = this.width / 2 - 100;
  int y = this.height / 4 - 10;

  this.addDrawableChild(ButtonWidget.builder(
    Text.literal("Настройка рук: " + (enabled ? "ВКЛ" : "ВЫКЛ")),
    btn -> {
     enabled = !enabled;
     btn.setMessage(Text.literal("Настройка рук: " + (enabled ? "ВКЛ" : "ВЫКЛ")));
    }).dimensions(centerX, y, 200, 20).build());

  this.addDrawableChild(ButtonWidget.builder(
    Text.literal("Щит-статус: " + (shieldStatusEnabled ? "ВКЛ" : "ВЫКЛ")),
    btn -> {
     shieldStatusEnabled = !shieldStatusEnabled;
     btn.setMessage(Text.literal("Щит-статус: " + (shieldStatusEnabled ? "ВКЛ" : "ВЫКЛ")));
    }).dimensions(centerX, y + 24, 200, 20).build());

  this.addDrawableChild(new ValueSlider(centerX, y + 52, 200, 20, "Размер", 0.3f, 1.5f, scale, v -> scale = v));
  this.addDrawableChild(new ValueSlider(centerX, y + 76, 200, 20, "Сдвиг X", -0.5f, 0.5f, offsetX, v -> offsetX = v));
  this.addDrawableChild(new ValueSlider(centerX, y + 100, 200, 20, "Сдвиг Y", -0.5f, 0.5f, offsetY, v -> offsetY = v));
  this.addDrawableChild(new ValueSlider(centerX, y + 124, 200, 20, "Сдвиг Z", -0.5f, 0.5f, offsetZ, v -> offsetZ = v));

  this.addDrawableChild(ButtonWidget.builder(Text.literal("Сбросить руки"), btn -> {
   scale = 0.75f;
   offsetX = 0.08f;
   offsetY = -0.06f;
   offsetZ = -0.05f;
   this.clearAndInit();
  }).dimensions(centerX, y + 152, 200, 20).build());
 }

 private static class ValueSlider extends SliderWidget {
  private final String label;
  private final float min, max;
  private final java.util.function.Consumer<Float> onChange;

  public ValueSlider(int x, int y, int w, int h, String label, float min, float max, float current, java.util.function.Consumer<Float> onChange) {
   super(x, y, w, h, Text.empty(), (current - min) / (max - min));
   this.label = label;
   this.min = min;
   this.max = max;
   this.onChange = onChange;
   updateMessage();
  }

  @Override
  protected void updateMessage() {
   float val = min + (float) this.value * (max - min);
   setMessage(Text.literal(String.format("%s: %.2f", label, val)));
  }

  @Override
  protected void applyValue() {
   float val = min + (float) this.value * (max - min);
   onChange.accept(val);
  }
 }
}
