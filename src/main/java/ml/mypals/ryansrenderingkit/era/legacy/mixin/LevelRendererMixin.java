package ml.mypals.ryansrenderingkit.era.legacy.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.ryansrenderingkit.render.MainRender;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// 1.16 renders from Fabric's WorldRenderEvents.AFTER_ENTITIES; 1.15's Fabric API has no world render events.
@Mixin(LevelRenderer.class)
public class LevelRendererMixin {
    //? if <1.16 {
    /*@Inject(method = "renderLevel", at = @At(value = "INVOKE_STRING",
            target = "Lnet/minecraft/util/profiling/ProfilerFiller;popPush(Ljava/lang/String;)V", args = "ldc=blockentities"))
    private void ryansrenderingkit$afterEntities(CallbackInfo ci, @Local(argsOnly = true) PoseStack poseStack,
                                                 @Local(argsOnly = true) float partialTick, @Local(argsOnly = true) Camera camera) {
        MainRender.render(poseStack, camera, partialTick);
    }
    *///?}
}
