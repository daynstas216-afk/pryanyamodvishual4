package myvisual.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// фон всех меню
@Mixin(Screen.class)
public class TitleMixin {
    @Inject(method = "renderBackground", at = @At("TAIL"))
    private void myvisual$menu(DrawContext c, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!((Object) this instanceof TitleScreen)) myvisual$draw(c);
    }

    @Inject(method = "renderPanoramaBackground", at = @At("TAIL"))
    private void myvisual$title(DrawContext c, float delta, CallbackInfo ci) {
        if ((Object) this instanceof TitleScreen) myvisual$draw(c);
    }

    private void myvisual$draw(DrawContext c) {
        Identifier id = Identifier.of("myvisual", "textures/pryanya.png");
        if (MinecraftClient.getInstance().getResourceManager().getResource(id).isEmpty()) return;
        int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight(), s = Math.max(w, h);
        c.drawTexture(RenderLayer::getGuiTextured, id, (w - s) / 2, (h - s) / 2, 0f, 0f, s, s, s, s);
    }
}
