package ml.mypals.ryansrenderingkit.era.meshdata.mixin;

import net.minecraft.client.gui.Font;
//? if >1.18.2 && <=1.21.1 {
/*import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.gen.Invoker;
*///?}
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Font.class)
public interface FontInvoker {
    //? if >1.18.2 && <=1.21.1 {
    /*@Invoker("renderText")
    float ryansrenderingkit$renderText(FormattedCharSequence text, float x, float y, int color, boolean dropShadow, Matrix4f matrix,
                                       MultiBufferSource bufferSource, Font.DisplayMode displayMode, int backgroundColor, int packedLight);
    *///?}
}
