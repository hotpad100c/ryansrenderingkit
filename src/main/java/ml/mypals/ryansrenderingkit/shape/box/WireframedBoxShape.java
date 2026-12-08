package ml.mypals.ryansrenderingkit.shape.box;

import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.utils.Compat;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.basics.tags.ExtractableShape;
import ml.mypals.ryansrenderingkit.shapeManagers.ShapeRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

import java.awt.*;
import java.util.function.Consumer;

public class WireframedBoxShape extends BoxShape implements ExtractableShape {
    public Color faceputColor;
    public Color edgeputColor;
    public float edgeWidth;
    public boolean lineSeeThrough;
    public BoxConstructionType constructionType;
    private BoxWireframeShape boxWireframeShape;
    private BoxFaceShape boxFaceShape;
    public Consumer<BoxTransformer> recordedTransformFunction;

    public WireframedBoxShape(RenderHint hint,
                              Consumer<BoxTransformer> transform,
                              Vec3 min,
                              Vec3 max,
                              Color faceputColor,
                              Color edgeputColor,
                              float edgeWidth,
                              boolean seeThrough,
                              boolean lineSeeThrough, BoxConstructionType constructionType) {
        super(hint, transform, min, max, faceputColor, seeThrough, constructionType);

        this.recordedTransformFunction = transform;
        this.faceputColor = faceputColor;
        this.edgeputColor = edgeputColor;
        this.edgeWidth = edgeWidth;
        this.lineSeeThrough = lineSeeThrough;
        this.constructionType = constructionType;
    }

    /** @deprecated Use the constructor that takes a {@link RenderHint}. */
    @Deprecated
    public WireframedBoxShape(RenderingType type,
                              Consumer<BoxTransformer> transform,
                              Vec3 min,
                              Vec3 max,
                              Color faceputColor,
                              Color edgeputColor,
                              float edgeWidth,
                              boolean seeThrough,
                              boolean lineSeeThrough, BoxConstructionType constructionType) {
        this(type.hint(), transform, min, max, faceputColor, edgeputColor, edgeWidth, seeThrough, lineSeeThrough, constructionType);
        this.type = type;
    }

    @Override
    public void addGroup(Identifier identifier) {
        boxWireframeShape = new BoxWireframeShape(
                renderHint(),
                recordedTransformFunction,
                this.getMin(),
                this.getMax(),
                this.edgeputColor,
                this.lineSeeThrough,
                this.edgeWidth,
                constructionType
        );
        addPart(Compat.id(identifier.getNamespace(), identifier.getPath() + "/wireframe"), boxWireframeShape);
        boxFaceShape = new BoxFaceShape(
                renderHint(),
                recordedTransformFunction,
                this.getMin(),
                this.getMax(),
                this.faceputColor,
                isSeeThrough(),
                constructionType
        );
        addPart(Compat.id(identifier.getNamespace(), identifier.getPath() + "/face"), boxFaceShape);
    }

    private void addPart(Identifier partId, Shape part) {
        drawLike(this, part);
        if (isTransient() && part.renderHint() == RenderHint.STATIC) {
            throw new UnsupportedOperationException("Buffered shapes cant be temporary, use IMMEDIATE or BATCH types for temporary shapes.");
        }
        ShapeRegistry.add(partId, part);
        part.setTransient(isTransient());
    }
    @Override
    public void discard() {
        getChildren().forEach(Shape::discard);
        ShapeRegistry.removeAll(getId());
    }
    @Override
    protected void generateRawGeometry(boolean lerp) {

    }
}
