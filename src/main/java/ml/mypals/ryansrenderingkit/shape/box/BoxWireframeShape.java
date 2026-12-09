package ml.mypals.ryansrenderingkit.shape.box;

import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.shape.basics.tags.DrawableLine;
import net.minecraft.world.phys.Vec3;

import java.awt.*;
import java.util.function.Consumer;

import ml.mypals.ryansrenderingkit.era.Era;

public class BoxWireframeShape extends BoxShape implements DrawableLine {

    public float edgeWidth;

    public BoxWireframeShape(RenderHint hint,
                             Consumer<BoxTransformer> transform,
                             Vec3 vec1,
                             Vec3 vec2,
                             Color edgeColor,
                             boolean seeThrough,
                             float edgeWidth,
                             BoxConstructionType constructionType) {

        super(hint, transform, vec1, vec2, edgeColor, seeThrough, constructionType);
        this.edgeWidth = Math.max(0.1f, edgeWidth);
        generateRawGeometry(false);
    }

    /** @deprecated Use the constructor that takes a {@link RenderHint}. */
    @Deprecated
    public BoxWireframeShape(RenderingType type,
                             Consumer<BoxTransformer> transform,
                             Vec3 vec1,
                             Vec3 vec2,
                             Color edgeColor,
                             boolean seeThrough,
                             float edgeWidth,
                             BoxConstructionType constructionType) {
        this(type.hint(), transform, vec1, vec2, edgeColor, seeThrough, edgeWidth, constructionType);
        this.type = type;
    }

    public void forceSetLineWidth(float width) {
        setLineWidth(width);
    }

    public void setLineWidth(float width) {
        this.edgeWidth = Math.max(0.1f, width);
        refresh();
    }

    @Override
    protected void generateRawGeometry(boolean lerp) {
        getModelVertexes().clear();

        BoxTransformer bt = (BoxTransformer) getTransformer();
        Vec3 d = bt.getDimension(lerp);

        double hx = d.x * 0.5;
        double hy = d.y * 0.5;
        double hz = d.z * 0.5;

        Vec3 v0 = new Vec3(-hx, -hy, -hz);
        Vec3 v1 = new Vec3(hx, -hy, -hz);
        Vec3 v2 = new Vec3(hx, -hy, hz);
        Vec3 v3 = new Vec3(-hx, -hy, hz);
        Vec3 v4 = new Vec3(-hx, hy, -hz);
        Vec3 v5 = new Vec3(hx, hy, -hz);
        Vec3 v6 = new Vec3(hx, hy, hz);
        Vec3 v7 = new Vec3(-hx, hy, hz);

        getModelVertexes().add(v0); // 0
        getModelVertexes().add(v1); // 1
        getModelVertexes().add(v2); // 2
        getModelVertexes().add(v3); // 3
        getModelVertexes().add(v4); // 4
        getModelVertexes().add(v5); // 5
        getModelVertexes().add(v6); // 6
        getModelVertexes().add(v7); // 7

        setIndexBuffer(new int[]{
                // Bottom
                0, 1, 1, 2, 2, 3, 3, 0,
                // Top
                4, 5, 5, 6, 6, 7, 7, 4,
                // Vert
                0, 4, 1, 5, 2, 6, 3, 7
        });
    }

    @Override
    protected void drawInternal(VertexBuilder builder) {
        Era.BACKEND.applyLineWidth(edgeWidth);

        builder.putColor(getBaseColor());

        for (int i = 0; i < getIndexBuffer().length; i += 2) {
            Vec3 start = getModelVertexes().get(getIndexBuffer()[i]);
            Vec3 end = getModelVertexes().get(getIndexBuffer()[i + 1]);
            addLineSegment(builder, start, end,this.edgeWidth);
        }
    }

    private void addLineSegment(VertexBuilder builder, Vec3 start, Vec3 end,float width) {
        builder.putLineSegment(start, end, width);
    }
}
