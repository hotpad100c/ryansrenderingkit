package ml.mypals.ryansrenderingkit.utils;

import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.ryansrenderingkit.era.Era;
import net.minecraft.resources.Identifier;
//? if >1.18.2 {
import org.joml.Quaternionf;
//?} else
//import com.mojang.math.Quaternion;

public final class Compat {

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
