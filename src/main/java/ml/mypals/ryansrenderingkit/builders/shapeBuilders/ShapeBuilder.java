package ml.mypals.ryansrenderingkit.builders.shapeBuilders;

import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.shape.Shape;
import net.minecraft.world.phys.Vec3;

import java.awt.*;

public interface ShapeBuilder<T extends ShapeBuilder<T>> {
    T pos(Vec3 center);

    T color(Color color);

    T seeThrough(boolean seeThrough);

    /** @deprecated Use {@link #build(RenderHint)}. */
    @Deprecated
    default Shape build(Shape.RenderingType type) {
        Shape shape = build(type.hint());
        shape.type = type;
        return shape;
    }

    // Builders written before RenderHint existed only implement build(RenderingType); implement at least one of the two.
    @SuppressWarnings("deprecation")
    default Shape build(RenderHint hint) {
        return build(hint.toRenderingType());
    }
}