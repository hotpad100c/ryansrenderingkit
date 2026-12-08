package ml.mypals.ryansrenderingkit.shape.box;

import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.shape.basics.tags.DrawableQuad;
import net.minecraft.world.phys.Vec3;

import java.awt.*;
import java.util.function.Consumer;


public class BoxFaceShape extends BoxShape implements DrawableQuad {

    public BoxFaceShape(RenderHint hint,
                        Consumer<BoxTransformer> transform,
                        Vec3 min,
                        Vec3 max,
                        Color faceputColor,
                        boolean seeThrough, BoxConstructionType constructionType) {
        super(hint, transform, min, max, faceputColor, seeThrough, constructionType);
        generateRawGeometry(false);
    }

    /** @deprecated Use the constructor that takes a {@link RenderHint}. */
    @Deprecated
    public BoxFaceShape(RenderingType type,
                        Consumer<BoxTransformer> transform,
                        Vec3 min,
                        Vec3 max,
                        Color faceputColor,
                        boolean seeThrough, BoxConstructionType constructionType) {
        this(type.hint(), transform, min, max, faceputColor, seeThrough, constructionType);
        this.type = type;
    }

    @Override
    protected void generateRawGeometry(boolean lerp) {
        getModelVertexes().clear();

        BoxTransformer bt = (BoxTransformer) getTransformer();
        Vec3 d = bt.getDimension(lerp);
        double hx = d.x * 0.5;
        double hy = d.y * 0.5;
        double hz = d.z * 0.5;

        getModelVertexes().add(new Vec3(-hx, -hy, -hz)); // 0
        getModelVertexes().add(new Vec3(hx, -hy, -hz)); // 1
        getModelVertexes().add(new Vec3(hx, hy, -hz)); // 2
        getModelVertexes().add(new Vec3(-hx, hy, -hz)); // 3
        getModelVertexes().add(new Vec3(-hx, -hy, hz)); // 4
        getModelVertexes().add(new Vec3(hx, -hy, hz)); // 5
        getModelVertexes().add(new Vec3(hx, hy, hz)); // 6
        getModelVertexes().add(new Vec3(-hx, hy, hz)); // 7

        setIndexBuffer(new int[]{
                // -Z
                0, 1, 2, 2, 3, 0,
                // +Z
                4, 6, 5, 6, 4, 7,
                // -Y
                0, 4, 1, 1, 4, 5,
                // +Y
                3, 2, 6, 6, 7, 3,
                // -X
                0, 3, 4, 4, 3, 7,
                // +X
                1, 5, 2, 2, 5, 6
        });
    }
}
