package ml.mypals.ryansrenderingkit.mixin;

import ml.mypals.ryansrenderingkit.RyansRenderingKit;
import ml.mypals.ryansrenderingkit.test.Debug;
//? if >=1.15 {
import net.minecraft.client.multiplayer.ClientLevel;
//?} else
//import net.minecraft.client.multiplayer.MultiPlayerLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(/*? if >=1.15 {*/ClientLevel/*?} else {*//*MultiPlayerLevel*//*?}*/.class)
public class ClientLevelMixin {
    @Inject(method = "tickEntities", at = @At("HEAD"))
    private void ryansrenderingkit$tickStart(CallbackInfo ci) {
        RyansRenderingKit.onLevelTickStart();
        Debug.onLevelTickStart((Level) (Object) this);
    }

    @Inject(method = /*? if >=26.1 {*/"tick"/*?} else {*//*"tickEntities"*//*?}*/, at = @At("TAIL"))
    private void ryansrenderingkit$tickEnd(CallbackInfo ci) {
        RyansRenderingKit.onLevelTickEnd(((Level) (Object) this).getGameTime());
    }
}
