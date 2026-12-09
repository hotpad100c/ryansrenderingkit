package ml.mypals.ryansrenderingkit.shape.model;

import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.shape.basics.core.LineLikeShape;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import ml.mypals.ryansrenderingkit.era.Era;
import java.awt.*;
import java.util.function.Consumer;

public class ObjModelShapeOutline extends ObjModelShape implements LineLikeShape {

    public float lineWidth;

    public ObjModelShapeOutline(RenderHint hint,
                                Consumer<SimpleLineTransformer> transform,
                                Identifier resourceLocation,
                                Vec3 center,
                                float lineWidth,
                                Color color,
                                boolean seeThrough) {
        super(hint, (d) -> {
        }, resourceLocation, center, color, seeThrough);

        setTransformer(new SimpleLineTransformer(this, lineWidth, center));
        setTransformFunction((t) -> transform.accept((SimpleLineTransformer) getTransformer()));

        this.lineWidth = lineWidth;
        setBaseColor(color);

        ((SimpleLineTransformer) getTransformer()).setWidth(this.lineWidth);
        getTransformer().setShapeWorldPivot(center);

        syncLastToTarget();
    }

    /** @deprecated Use the constructor that takes a {@link RenderHint}. */
    @Deprecated
    public ObjModelShapeOutline(RenderingType type,
                                Consumer<SimpleLineTransformer> transform,
                                Identifier resourceLocation,
                                Vec3 center,
                                float lineWidth,
                                Color color,
                                boolean seeThrough) {
        this(type.hint(), transform, resourceLocation, center, lineWidth, color, seeThrough);
        this.type = type;
    }

    @Override
    public void setLineWidth(float width) {
        this.lineWidth = width;
        if (getTransformer() instanceof SimpleLineTransformer slt) {
            slt.setWidth(width);
        }
        refresh();
    }

    @Override
    public float getLineWidth(boolean lerp) {
        return ((SimpleLineTransformer) getTransformer()).getWidth(lerp);
    }

    @Override
    protected void generateRawGeometry(boolean lerp) {
        super.generateRawGeometry(lerp);
    }

    @Override
    protected void drawInternal(VertexBuilder builder) {
        if (getModelVertexes().isEmpty() || getIndexBuffer() == null || getIndexBuffer().length < 3)
            return;
        Era.BACKEND.applyLineWidth(this.lineWidth);
        builder.putColor(getBaseColor());

        for (int[] face : model.faces) {
            int n = face.length;
            if (n < 2) continue;

            for (int i = 0; i < n; i++) {
                Vec3 v0 = getModelVertexes().get(face[i]);
                Vec3 v1 = getModelVertexes().get(face[(i + 1) % n]);

                addLineSegment(builder, v0, v1,getLineWidth(true));
            }
        }

    }
}

