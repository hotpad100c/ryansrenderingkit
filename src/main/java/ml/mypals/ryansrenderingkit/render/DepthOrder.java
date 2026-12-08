package ml.mypals.ryansrenderingkit.render;

import ml.mypals.ryansrenderingkit.era.Era;
import ml.mypals.ryansrenderingkit.shape.Shape;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

/** Orders shapes back to front from the camera, so translucent ones blend over what lies behind them. */
public final class DepthOrder {
    private static final class Keyed {
        final Shape shape;
        final double distanceSq;

        Keyed(Shape shape, double distanceSq) {
            this.shape = shape;
            this.distanceSq = distanceSq;
        }
    }

    private static final Comparator<Keyed> FARTHEST_FIRST = (a, b) -> Double.compare(b.distanceSq, a.distanceSq);

    private DepthOrder() {
    }

    public static Vec3 cameraPosition() {
        return Era.BACKEND.cameraPosition(Minecraft.getInstance().gameRenderer.mainCamera());
    }

    /** Each shape's distance is computed once, not inside the comparator. */
    public static List<Shape> farthestFirst(Collection<Shape> shapes, Vec3 camera) {
        List<Keyed> keyed = new ArrayList<>(shapes.size());
        for (Shape shape : shapes) {
            keyed.add(new Keyed(shape, shape.getTransformer().getWorldPivot().distanceToSqr(camera)));
        }
        keyed.sort(FARTHEST_FIRST);
        List<Shape> ordered = new ArrayList<>(keyed.size());
        for (Keyed k : keyed) {
            ordered.add(k.shape);
        }
        return ordered;
    }
}
