package myvisual.mixin;

import myvisual.Skins;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayerEntity.class)
public class SkinMixin {
    @Inject(method = "getSkinTextures", at = @At("HEAD"), cancellable = true)
    private void myvisual$skin(CallbackInfoReturnable<SkinTextures> cir) {
        if (Skins.index == 0 || (Object) this != MinecraftClient.getInstance().player) return;
        cir.setReturnValue(new SkinTextures(
                Identifier.ofVanilla("textures/entity/player/wide/" + Skins.NAMES[Skins.index] + ".png"),
                null, null, null, SkinTextures.Model.WIDE, true));
    }
}
