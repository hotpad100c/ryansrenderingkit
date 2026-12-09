package ml.mypals.ryansrenderingkit.shapeManagers;

import ml.mypals.ryansrenderingkit.shape.Shape;
import net.minecraft.resources.Identifier;

/** A shape added with {@link ShapeRegistry#add}; {@link #remove()} takes it (and its children) out again. */
public final class ShapeHandle {
    private final Identifier id;
    private final Shape shape;

    ShapeHandle(Identifier id, Shape shape) {
        this.id = id;
        this.shape = shape;
    }

    public Identifier id() {
        return id;
    }

    public Shape shape() {
        return shape;
    }

    /** See {@link Shape#refresh()}. */
    public void refresh() {
        shape.refresh();
    }

    public void remove() {
        shape.discard();
    }
}
