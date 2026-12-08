package ml.mypals.ryansrenderingkit.utils;

import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.ryansrenderingkit.era.Era;
import net.minecraft.resources.Identifier;
//? if >1.18.2 {
import org.joml.Quaternionf;
//?} else
//import com.mojang.math.Quaternion;

public final class Compat {

    /** Full block and sky light; LightTexture.FULL_BRIGHT does not exist before 1.17. */
    public static final int FULL_BRIGHT = 0xF000F0;

    private Compat() {
    }

    public static Identifier id(String namespace, String path) {
        return Era.BACKEND.id(namespace, path);
    }

    public static void rotate(PoseStack stack, /*? if >1.18.2 {*/Quaternionf/*?} else {*//*Quaternion*//*?}*/ rotation) {
        //? if >=26.3 {
        stack.rotate(rotation);
        //?} else
        //stack.mulPose(rotation);
    }
}
