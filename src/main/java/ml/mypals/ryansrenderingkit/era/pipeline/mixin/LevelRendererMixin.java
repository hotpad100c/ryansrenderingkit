package ml.mypals.ryansrenderingkit.era.pipeline.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.ryansrenderingkit.render.MainRender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public class LevelRendererMixin {
    @Unique
    private PoseStack ryansrenderingkit$poseStack;

    @ModifyExpressionValue(method = "method_62214", at = @At(value = "NEW", target = "com/mojang/blaze3d/vertex/PoseStack"))
    private PoseStack ryansrenderingkit$capturePoseStack(PoseStack poseStack) {
        this.ryansrenderingkit$poseStack = poseStack;
        return poseStack;
    }

    //? if >=1.21.9 {
    @Inject(method = "method_62214", at = @At(value = "INVOKE:LAST",
            target = "Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;endBatch()V"))
    //?} else
    //@Inject(method = "method_62214", at = @At("RETURN"))
    private void ryansrenderingkit$renderShapes(CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        MainRender.render(this.ryansrenderingkit$poseStack, minecraft.gameRenderer.mainCamera(),
                minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true));
    }
}
