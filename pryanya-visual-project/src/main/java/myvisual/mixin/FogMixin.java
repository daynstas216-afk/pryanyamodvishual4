package myvisual.mixin;

import myvisual.Module;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Fog;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BackgroundRenderer.class)
public class FogMixin {
    @Inject(method = "getFogColor", at = @At("RETURN"), cancellable = true)
    private static void myvisual$fog(CallbackInfoReturnable<Vector4f> cir) {
        if (!Module.FOG.on) return;
        int c = Module.COLORS[Module.fogIndex];
        cir.setReturnValue(new Vector4f((c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f, 1f));
    }

    @Inject(method = "applyFog", at = @At("RETURN"), cancellable = true)
    private static void myvisual$thick(CallbackInfoReturnable<Fog> cir) {
        if (!Module.FOG.on) return;
        int c = Module.COLORS[Module.fogIndex];
        cir.setReturnValue(new Fog(Module.fogDist * 0.1f, Module.fogDist, cir.getReturnValue().shape(),
                (c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f, 1f));
    }
}
