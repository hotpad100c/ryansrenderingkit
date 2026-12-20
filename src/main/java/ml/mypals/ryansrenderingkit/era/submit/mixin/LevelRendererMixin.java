package ml.mypals.ryansrenderingkit.era.submit.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.vertex.PoseStack;
//? if >=26.2 {
import com.llamalad7.mixinextras.sugar.Local;
import ml.mypals.ryansrenderingkit.era.submit.SubmitFrame;
import net.minecraft.client.renderer.SubmitNodeCollector;
//?}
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

    @ModifyExpressionValue(method = /*? if >=26.2 {*/"submitFeatures"/*?} else {*//*"lambda$addMainPass$0"*//*?}*/, at = @At(value = "NEW", target = "com/mojang/blaze3d/vertex/PoseStack"))
    private PoseStack ryansrenderingkit$capturePoseStack(PoseStack poseStack) {
        this.ryansrenderingkit$poseStack = poseStack;
        return poseStack;
    }

    @Unique
    private void ryansrenderingkit$renderShapes() {
        Minecraft minecraft = Minecraft.getInstance();
        MainRender.render(this.ryansrenderingkit$poseStack, minecraft.gameRenderer.mainCamera(),
                minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true));
    }

    //? if >=26.2 {
    @Inject(method = "submitFeatures", at = @At("RETURN"))
    private void ryansrenderingkit$submitShapes(CallbackInfo ci, @Local(argsOnly = true) SubmitNodeCollector collector) {
        SubmitFrame.collect(collector, this::ryansrenderingkit$renderShapes);
    }
    //?}

    //? if >=26.4 {
    /*@Inject(method = "lambda$addMainPass$0", at = @At(value = "INVOKE",
            target = "Lcom/mojang/renderpearl/api/commands/RenderPass;close()V", ordinal = 0, shift = At.Shift.AFTER))
    *///?} else
    @Inject(method = "lambda$addMainPass$0", at = @At("RETURN"))
    private void ryansrenderingkit$endMainPass(CallbackInfo ci) {
        //? if >=26.2 {
        SubmitFrame.drawPendingBuffered();
        //?} else
        //ryansrenderingkit$renderShapes();
    }
}
