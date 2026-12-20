package ml.mypals.ryansrenderingkit.era.legacy.mixin;

import com.mojang.math.Matrix4f;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
//? if >=1.16 {
import net.minecraft.util.FormattedCharSequence;
//?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Font.class)
public interface FontInvoker {
    @Invoker("renderText")
    float ryansrenderingkit$renderText(/*? if >=1.16 {*/FormattedCharSequence/*?} else {*//*String*//*?}*/ text, float x, float y, int color,
                                       boolean dropShadow, Matrix4f matrix, MultiBufferSource bufferSource,
                                       boolean seeThrough, int backgroundColor, int packedLight);
}
