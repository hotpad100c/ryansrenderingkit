package ml.mypals.ryansrenderingkit.builders.shapeBuilders;

import ml.mypals.ryansrenderingkit.shape.Shape;
import net.minecraft.world.phys.Vec3;

import java.awt.*;
import java.util.function.Consumer;

public abstract class BaseBuilder<T extends BaseBuilder<T, R>, R> implements ShapeBuilder<T> {

    protected Vec3 center = Vec3.ZERO;
    protected Color color = Color.WHITE;
    protected boolean seeThrough = false;

    private Consumer<Shape> ticker;

    private TransformerSupplier<R> transformerSupplier = () -> (t) -> {
    };

    @SuppressWarnings("unchecked")
    protected T self() {
        return (T) this;
    }

    @Override
    public T pos(Vec3 center) {
        this.center = center;
        return self();
    }

    @Override
    public T color(Color color) {
        this.color = color;
        return self();
    }

    public T color(int color) {
        return this.color(new Color(color));
    }

    @Override
    public T seeThrough(boolean seeThrough) {
        this.seeThrough = seeThrough;
        return self();
    }

    public T transform(Consumer<R> transformer) {
        this.transformerSupplier = () -> transformer;
        return self();
    }

    public T transform(TransformerSupplier<R> supplier) {
        this.transformerSupplier = supplier;
        return self();
    }

    /** Called once per client tick while the built shape is added; see {@link Shape#setTicker}. */
    public T ticker(Consumer<Shape> ticker) {
        this.ticker = ticker;
        return self();
    }

    protected <S extends Shape> S withTicker(S shape) {
        if (ticker != null) shape.setTicker(ticker);
        return shape;
    }

    protected Consumer<R> getTransformer() {
        return transformerSupplier.get();
    }

    /** @deprecated Use {@link #build(ml.mypals.ryansrenderingkit.shape.RenderHint)}. */
    @Deprecated
    @Override
    public Shape build(Shape.RenderingType type) {
        return ShapeBuilder.super.build(type);
    }

    @FunctionalInterface
    public interface TransformerSupplier<X> {
        Consumer<X> get();
    }
}
