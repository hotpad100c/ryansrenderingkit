package ml.mypals.ryansrenderingkit.era.meshdata.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.ryansrenderingkit.render.MainRender;
import net.minecraft.client.Camera;
//? if >1.20.6 {
import net.minecraft.client.DeltaTracker;
//?}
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

    @ModifyExpressionValue(method = /*? if >1.21.1 {*/"method_62214"/*?} else {*//*"renderLevel"*//*?}*/, at = @At(value = "NEW", target = "com/mojang/blaze3d/vertex/PoseStack"))
    private PoseStack ryansrenderingkit$capturePoseStack(PoseStack poseStack) {
        this.ryansrenderingkit$poseStack = poseStack;
        return poseStack;
    }

    //? if >1.21.1 {
    @Inject(method = "method_62214", at = @At("RETURN"))
    //?} else {
    /*@Inject(method = "renderLevel", at = @At(value = "INVOKE_STRING",
            target = "Lnet/minecraft/util/profiling/ProfilerFiller;popPush(Ljava/lang/String;)V", args = "ldc=blockentities"))
    *///?}
    private void ryansrenderingkit$renderShapes(CallbackInfo ci, @Local(argsOnly = true) Camera camera,
                                                @Local(argsOnly = true) /*? if >1.20.6 {*/DeltaTracker/*?} else {*//*float*//*?}*/ delta) {
        MainRender.render(this.ryansrenderingkit$poseStack, camera, delta/*? if >1.20.6 {*/.getGameTimeDeltaPartialTick(true)/*?}*/);
    }
}
