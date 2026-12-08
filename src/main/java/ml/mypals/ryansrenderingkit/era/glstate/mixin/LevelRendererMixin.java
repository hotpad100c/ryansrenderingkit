package ml.mypals.ryansrenderingkit.era.glstate.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.ryansrenderingkit.render.MainRender;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Entities are drawn with the camera rotation in the GL model-view matrix and camera-relative positions,
// so shapes start from an identity pose here.
@Mixin(LevelRenderer.class)
public class LevelRendererMixin {
    @Inject(method = "renderEntities", at = @At("TAIL"))
    private void ryansrenderingkit$afterEntities(Camera camera, net.minecraft.client.renderer.culling.Culler culler,
                                                 float partialTick, CallbackInfo ci) {
        MainRender.render(new PoseStack(), camera, partialTick);
    }
}
