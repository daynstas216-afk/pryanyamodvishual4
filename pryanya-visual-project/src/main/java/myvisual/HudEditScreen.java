package myvisual;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class HudEditScreen extends Screen {
    private int drag = 0;
    private double dx, dy;

    public HudEditScreen() {
        super(Text.literal("HUD"));
    }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {}

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        c.fill(Module.hudX, Module.hudY, Module.hudX + 150, Module.hudY + 34, 0x80FFFFFF);
        c.fill(Module.targetX, Module.targetY, Module.targetX + 120, Module.targetY + 36, 0x80FF8800);
        c.drawCenteredTextWithShadow(textRenderer, "Тяни блоки мышкой, Esc - готово", width / 2, height - 40, 0xFFFFFFFF);
    }

    private boolean over(double mx, double my, int x, int y, int w) {
        return mx >= x && mx < x + w && my >= y && my < y + 36;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        drag = over(mx, my, Module.hudX, Module.hudY, 150) ? 1
                : over(mx, my, Module.targetX, Module.targetY, 120) ? 2 : 0;
        dx = mx - (drag == 1 ? Module.hudX : Module.targetX);
        dy = my - (drag == 1 ? Module.hudY : Module.targetY);
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double deltaX, double deltaY) {
        if (drag == 1) {
            Module.hudX = (int) (mx - dx);
            Module.hudY = (int) (my - dy);
        } else if (drag == 2) {
            Module.targetX = (int) (mx - dx);
            Module.targetY = (int) (my - dy);
        }
        return true;
    }

    @Override
    public boolean shouldPause() { return false; }
}
