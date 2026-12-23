package myvisual.mixin;

import myvisual.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class CrosshairMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void myvisual$crosshair(DrawContext context, RenderTickCounter counter, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!Module.CROSSHAIR.on || !client.options.getPerspective().isFirstPerson()) return;

        int x = context.getScaledWindowWidth() / 2;
        int y = context.getScaledWindowHeight() / 2;
        int color = 0xFF00FF88; // цвет прицела
        int gap = 2;            // отступ от центра
        int len = 4;            // длина линий

        context.fill(x - gap - len, y, x - gap, y + 1, color);
        context.fill(x + gap + 1, y, x + gap + 1 + len, y + 1, color);
        context.fill(x, y - gap - len, x + 1, y - gap, color);
        context.fill(x, y + gap + 1, x + 1, y + gap + 1 + len, color);
        ci.cancel();
    }
}
