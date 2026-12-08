package ml.mypals.ryansrenderingkit.shapeManagers;

import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.ryansrenderingkit.builderManager.EmptyBuilderManager;
import ml.mypals.ryansrenderingkit.render.DepthOrder;
import ml.mypals.ryansrenderingkit.shape.Shape;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.stream.Collectors;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;


public class EmptyShapeManager {
    public String id;
    public EmptyShapeGroup shapeGroup;
    public EmptyBuilderManager builderManager;
    /** @deprecated Ordered by distance to the world origin; shapes are now drawn in {@link DepthOrder} from the camera. */
    @Deprecated
    public static Comparator<Shape> SHAPE_ORDER_COMPARATOR = (s1, s2) -> {
        Vec3 shape1Pos = s1.getTransformer().getWorldPivot();
        Vec3 shape2Pos = s2.getTransformer().getWorldPivot();
        double distance1 = shape1Pos.lengthSqr(); // Square of distance for efficiency
        double distance2 = shape2Pos.lengthSqr();
        return Double.compare(distance2, distance1);
    };

    public EmptyShapeManager(EmptyBuilderManager builderManager, String id) {
        this.id = id;
        shapeGroup = new EmptyShapeGroup();
        this.builderManager = builderManager;
    }

    public void syncShapeTransform() {
        shapeGroup.syncShapeTransform();
    }

    public void addShape(Identifier identifier, Shape shape) {
        shapeGroup.addShape(identifier, shape);
    }

    public void removeShape(Identifier identifier) {
        shapeGroup.removeShape(identifier);
    }

    public void removeShapes(Identifier root) {
        shapeGroup.removeShapes(root);
    }

    public void draw(PoseStack matrixStack, float tickDelta) {
        shapeGroup.drawAll(builderManager, matrixStack, tickDelta);
    }

    public void clearTempAfterRender() {
        shapeGroup.clearTemp();
    }

    public static class EmptyShapeGroup {
        public ConcurrentHashMap<Identifier, Shape> shapeMap = new ConcurrentHashMap<>();

        public void addShape(Identifier id, Shape shape) {
            shapeMap.put(id, shape);
        }

        public void removeShape(@NotNull Identifier identifier) {
            shapeMap.remove(identifier);
        }

        public void removeShapes(@NotNull Identifier identifier) {
            shapeMap.entrySet().removeIf(entry -> ShapeRegistry.isUnder(entry.getKey(), identifier));
        }

        public void clear() {
            shapeMap.clear();
        }

        public void clearTemp() {
            shapeMap.values().stream().filter(Shape::isTransient).collect(Collectors.toList()).forEach(Shape::discard);
        }

        public void syncShapeTransform() {
            for (Shape shape : shapeMap.values()) {
                shape.syncLastToTarget();
            }
        }

        public void drawAll(EmptyBuilderManager builderManager, PoseStack matrixStack, float tickDelta) {
            if (!shapeMap.isEmpty()) {
                List<Shape> sortedShapes = DepthOrder.farthestFirst(shapeMap.values(), DepthOrder.cameraPosition());
                for (Shape shape : sortedShapes) {
                    builderManager.draw(builder -> {
                        shape.draw(true, builder, matrixStack, tickDelta);
                    });
                }
            }
        }
    }
}
