package ml.mypals.ryansrenderingkit.shape.box;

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

    public WireframedBoxShape(RenderingType type,
                              Consumer<BoxTransformer> transform,
                              Vec3 min,
                              Vec3 max,
                              Color faceputColor,
                              Color edgeputColor,
                              float edgeWidth,
                              boolean seeThrough,
                              boolean lineSeeThrough, BoxConstructionType constructionType) {
        super(type, transform, min, max, faceputColor, seeThrough, constructionType);

        this.recordedTransformFunction = transform;
        this.faceputColor = faceputColor;
        this.edgeputColor = edgeputColor;
        this.edgeWidth = edgeWidth;
        this.lineSeeThrough = lineSeeThrough;
        this.constructionType = constructionType;
    }

    @Override
    public void addGroup(Identifier identifier) {
        boxWireframeShape = new BoxWireframeShape(
                this.type,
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
                this.type,
                recordedTransformFunction,
                this.getMin(),
                this.getMax(),
                this.faceputColor,
                this.seeThrough,
                constructionType
        );
        addPart(Compat.id(identifier.getNamespace(), identifier.getPath() + "/face"), boxFaceShape);
    }

    private void addPart(Identifier partId, Shape part) {
        if (isTemp && part.type == RenderingType.BUFFERED) {
            throw new UnsupportedOperationException("Buffered shapes cant be temporary, use IMMEDIATE or BATCH types for temporary shapes.");
        }
        ShapeRegistry.add(partId, part);
        part.isTemp = isTemp;
    }
    @Override
    public void discard() {
        children.forEach(Shape::discard);
        ShapeRegistry.removeAll(this.id);
    }
    @Override
    protected void generateRawGeometry(boolean lerp) {

    }
}
