package ml.mypals.ryansrenderingkit.era.legacy.mixin;

import ml.mypals.ryansrenderingkit.era.legacy.command.LegacyCommands;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {
    //? if <1.16 {
    /*@Inject(method = "chat", at = @At("HEAD"), cancellable = true)
    private void ryansrenderingkit$runClientCommand(String message, CallbackInfo ci) {
        if (message.startsWith("/") && LegacyCommands.execute(message.substring(1))) {
            ci.cancel();
        }
    }
    *///?}
}
