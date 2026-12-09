package ml.mypals.ryansrenderingkit.shapeManagers;

import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.ryansrenderingkit.builderManager.BuilderManager;
import ml.mypals.ryansrenderingkit.render.DepthOrder;
import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.shape.Shape;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.stream.Collectors;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Predicate;

import static ml.mypals.ryansrenderingkit.RyansRenderingKit.LOGGER;
import static ml.mypals.ryansrenderingkit.RyansRenderingKit.RENDER_PROFILER;

public class ShapeManager {
    public String id;
    public ShapeGroup immediateShapeGroup;
    public ShapeGroup batchShapeGroup;
    public ShapeGroup bufferedShapeGroup;
    public BuilderManager builderManager;

    private final BufferedRegions bufferedRegions;

    /** @deprecated Ordered by distance to the world origin; shapes are now drawn in {@link DepthOrder} from the camera. */
    @Deprecated
    public static Comparator<Shape> SHAPE_ORDER_COMPARATOR = (s1, s2) -> Double.compare(
            s2.getTransformer().getWorldPivot().lengthSqr(),
            s1.getTransformer().getWorldPivot().lengthSqr()
    );

    public ShapeManager(BuilderManager builderManager, String id) {
        this.id = id;
        this.builderManager = builderManager;
        immediateShapeGroup = new ShapeGroup();
        batchShapeGroup = new ShapeGroup();
        bufferedShapeGroup = new ShapeGroup();
        bufferedRegions = new BufferedRegions(id, builderManager.renderMethod);
    }

    public void syncShapeTransform() {
        immediateShapeGroup.syncShapeTransform();
        batchShapeGroup.syncShapeTransform();
    }

    public void addShape(Identifier identifier, Shape shape) {
        if (shape.renderHint() == RenderHint.STATIC) {
            if (shape.isTransient())
                throw new UnsupportedOperationException("Buffered shapes cant be temporary, use IMMEDIATE or BATCH types for temporary shapes.");
            bufferedShapeGroup.addShape(identifier, shape);
            bufferedRegions.add(identifier, shape);
        } else if (shape.drawnAlone()) {
            immediateShapeGroup.addShape(identifier, shape);
        } else {
            batchShapeGroup.addShape(identifier, shape);
        }
    }

    public void removeShape(Identifier identifier) {
        immediateShapeGroup.removeShape(identifier);
        batchShapeGroup.removeShape(identifier);
        bufferedShapeGroup.removeShape(identifier);
        bufferedRegions.remove(identifier);
    }

    /** Rebuilds the STATIC shape {@code identifier} at its current place on the next frame; other shapes need no refresh. */
    public void refreshShape(Identifier identifier) {
        bufferedRegions.refresh(identifier);
    }

    BufferedRegions bufferedRegions() {
        return bufferedRegions;
    }

    public void removeShapes(Identifier root) {
        immediateShapeGroup.removeShapes(root);
        batchShapeGroup.removeShapes(root);
        bufferedShapeGroup.removeShapes(root);
        bufferedRegions.removeIf(id -> ShapeRegistry.isUnder(id, root));
    }

    public void clearTempAfterRender() {
        immediateShapeGroup.clearTemp();
        batchShapeGroup.clearTemp();
    }

    public void draw(PoseStack matrixStack, float tickDelta) {
        RENDER_PROFILER.push("batchDraw");
        batchShapeGroup.drawBatched(builderManager, matrixStack, tickDelta);
        RENDER_PROFILER.pop();
        RENDER_PROFILER.push("singleDraw");
        immediateShapeGroup.drawImmediate(builderManager, matrixStack, tickDelta);
        RENDER_PROFILER.pop();
        builderManager.flushDraws();
        RENDER_PROFILER.push("bufferedDraw");
        bufferedRegions.rebuildDirty();
        bufferedRegions.draw();
        RENDER_PROFILER.pop();
    }

    public static class ShapeGroup {
        public static final int REMOVED_NORMAL      = 1;
        public static final int REMOVED_SEE_THROUGH = 2;

        public ConcurrentHashMap<Identifier, Shape> normalShapeMap     = new ConcurrentHashMap<>();
        public ConcurrentHashMap<Identifier, Shape> seeThroughShapeMap = new ConcurrentHashMap<>();

        private void forBothMaps(Consumer<ConcurrentHashMap<Identifier, Shape>> action) {
            action.accept(normalShapeMap);
            action.accept(seeThroughShapeMap);
        }

        public void addShape(Identifier id, Shape shape) {
            (shape.isSeeThrough() ? seeThroughShapeMap : normalShapeMap).put(id, shape);
        }

        public boolean removeShape(@NotNull Identifier identifier) {
            return removeShapeTracked(identifier) != 0;
        }

        public int removeShapeTracked(@NotNull Identifier identifier) {
            int flags = 0;
            if (normalShapeMap.remove(identifier)      != null) flags |= REMOVED_NORMAL;
            if (seeThroughShapeMap.remove(identifier)  != null) flags |= REMOVED_SEE_THROUGH;
            return flags;
        }

        public boolean removeShapes(@NotNull Identifier identifier) {
            return removeShapesTracked(identifier) != 0;
        }

        public int removeShapesTracked(@NotNull Identifier identifier) {
            Predicate<Map.Entry<Identifier, Shape>> pred = entry -> ShapeRegistry.isUnder(entry.getKey(), identifier);

            int flags = 0;
            if (normalShapeMap.entrySet().removeIf(pred))      flags |= REMOVED_NORMAL;
            if (seeThroughShapeMap.entrySet().removeIf(pred))  flags |= REMOVED_SEE_THROUGH;
            return flags;
        }

        public void clear()     { forBothMaps(Map::clear); }

        public void clearTemp() {
            forBothMaps(map -> map.values().stream().filter(Shape::isTransient).collect(Collectors.toList()).forEach(Shape::discard));
        }

        public void syncShapeTransform() {
            forBothMaps(map -> map.values().forEach(Shape::syncLastToTarget));
        }

        public void drawImmediate(BuilderManager builderManager, PoseStack matrixStack, float tickDelta) {
            Vec3 camera = DepthOrder.cameraPosition();
            for (Shape shape : DepthOrder.farthestFirst(normalShapeMap.values(), camera)) {
                builderManager.drawImmediate(shape, builder -> shape.draw(true, builder, matrixStack, tickDelta));
            }
            for (Shape shape : DepthOrder.farthestFirst(seeThroughShapeMap.values(), camera)) {
                builderManager.drawImmediate(shape, builder -> shape.draw(true, builder, matrixStack, tickDelta));
            }
        }

        public void drawBatched(BuilderManager builderManager, PoseStack matrixStack, float tickDelta) {
            Vec3 camera = normalShapeMap.isEmpty() && seeThroughShapeMap.isEmpty() ? null : DepthOrder.cameraPosition();
            if (!normalShapeMap.isEmpty()) {
                List<Shape> ordered = DepthOrder.farthestFirst(normalShapeMap.values(), camera);
                builderManager.drawBatch(matrixStack, builder -> {
                    for (Shape shape : ordered) shape.draw(true, builder, matrixStack, tickDelta);
                }, false);
            }
            if (!seeThroughShapeMap.isEmpty()) {
                List<Shape> ordered = DepthOrder.farthestFirst(seeThroughShapeMap.values(), camera);
                builderManager.drawBatch(matrixStack, builder -> {
                    for (Shape shape : ordered) shape.draw(true, builder, matrixStack, tickDelta);
                }, true);
            }
        }

        public void drawBuffered(BuilderManager builderManager) {
            builderManager.drawVBO();
        }
    }
}
