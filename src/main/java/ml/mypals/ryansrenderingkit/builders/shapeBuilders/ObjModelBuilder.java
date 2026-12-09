package ml.mypals.ryansrenderingkit.builders.shapeBuilders;

import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.model.ObjModelShape;
import ml.mypals.ryansrenderingkit.transform.shapeTransformers.DefaultTransformer;
import net.minecraft.resources.Identifier;

public class ObjModelBuilder extends BaseBuilder<ObjModelBuilder, DefaultTransformer> {
    private Identifier resourceLocation;

    public ObjModelBuilder model(Identifier resourceLocation) {
        this.resourceLocation = resourceLocation;
        return this;
    }

    @Override
    public ObjModelShape build(RenderHint hint) {
        @SuppressWarnings("unchecked")
        var t = getTransformer();
        return withTicker(new ObjModelShape(hint, t, resourceLocation, center, color, seeThrough));
    }

    /** @deprecated Use {@link #build(RenderHint)}. */
    @Override
    @Deprecated
    public ObjModelShape build(Shape.RenderingType type) {
        ObjModelShape shape = build(type.hint());
        shape.type = type;
        return shape;
    }
}