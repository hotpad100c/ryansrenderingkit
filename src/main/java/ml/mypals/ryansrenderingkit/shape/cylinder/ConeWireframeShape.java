package ml.mypals.ryansrenderingkit.shape.cylinder;

import ml.mypals.ryansrenderingkit.shape.RenderHint;
import net.minecraft.world.phys.Vec3;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ConeWireframeShape extends CylinderWireframeShape {

    public ConeWireframeShape(RenderHint hint,
                              Consumer<CylinderWireframeTransformer> transform,
                              CircleAxis circleAxis, Vec3 center,
                              int segments, float radius, float height,
                              float lineWidth, Color color, boolean seeThrough) {
        super(hint, transform, circleAxis, center, segments, radius, height, lineWidth, color, seeThrough);
    }

    /** @deprecated Use the constructor that takes a {@link RenderHint}. */
    @Deprecated
    public ConeWireframeShape(RenderingType type,
                              Consumer<CylinderWireframeTransformer> transform,
                              CircleAxis circleAxis, Vec3 center,
                              int segments, float radius, float height,
                              float lineWidth, Color color, boolean seeThrough) {
        this(type.hint(), transform, circleAxis, center, segments, radius, height, lineWidth, color, seeThrough);
        this.type = type;
    }

    private List<Vec3> generateConeVertices(double halfH, int segments, float radius, CircleAxis axis) {
        List<Vec3> vertices = new ArrayList<>();

        for (int i = 0; i < segments; i++) {
            double theta = 2 * Math.PI * i / segments;
            double c = Math.cos(theta);
            double s = Math.sin(theta);

            Vec3 point = switch (axis) {
                case X -> new Vec3(-halfH, radius * c, radius * s);
                case Y -> new Vec3(radius * c, -halfH, radius * s);
                case Z -> new Vec3(radius * c, radius * s, -halfH);
            };
            vertices.add(point);
        }

        Vec3 apex = switch (axis) {
            case X -> new Vec3(halfH, 0, 0);
            case Y -> new Vec3(0, halfH, 0);
            case Z -> new Vec3(0, 0, halfH);
        };
        vertices.add(apex);

        Vec3 baseCenter = switch (axis) {
            case X -> new Vec3(-halfH, 0, 0);
            case Y -> new Vec3(0, -halfH, 0);
            case Z -> new Vec3(0, 0, -halfH);
        };
        vertices.add(baseCenter);

        return vertices;
    }

    @Override
    protected void generateRawGeometry(boolean lerp) {
        getModelVertexes().clear();
        List<Integer> indices = new ArrayList<>();

        float height = ((CylinderWireframeTransformer) getTransformer()).getHeight(lerp);
        int segments = ((CylinderWireframeTransformer) getTransformer()).getSegments(lerp);
        float radius = ((CylinderWireframeTransformer) getTransformer()).getRadius(lerp);
        double halfH = height / 2.0;

        List<Vec3> verts = generateConeVertices(halfH, segments, radius, axis);
        getModelVertexes().addAll(verts);

        int apexIndex = segments;

        for (int i = 0; i < segments; i++) {
            int next = (i + 1) % segments;
            indices.add(i);
            indices.add(next);
        }

        for (int i = 0; i < segments; i++) {
            indices.add(i);
            indices.add(apexIndex);
        }

        setIndexBuffer(indices.stream().mapToInt(Integer::intValue).toArray());
    }

}

