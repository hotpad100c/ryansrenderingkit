package ml.mypals.ryansrenderingkit.shapeManagers;

import ml.mypals.ryansrenderingkit.render.RenderLayer;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.basics.tags.DrawableLine;
import ml.mypals.ryansrenderingkit.shape.basics.tags.EmptyMesh;
import ml.mypals.ryansrenderingkit.shape.basics.tags.ExtractableShape;
import ml.mypals.ryansrenderingkit.shape.box.BoxFaceShape;
import ml.mypals.ryansrenderingkit.shape.box.BoxWireframeShape;
import ml.mypals.ryansrenderingkit.shape.cylinder.ConeShape;
import ml.mypals.ryansrenderingkit.shape.cylinder.ConeWireframeShape;
import ml.mypals.ryansrenderingkit.shape.cylinder.CylinderShape;
import ml.mypals.ryansrenderingkit.shape.cylinder.CylinderWireframeShape;
import ml.mypals.ryansrenderingkit.shape.line.LineShape;
import ml.mypals.ryansrenderingkit.shape.line.StripLineShape;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.BlockShape;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.EntityShape;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.ItemShape;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.TextShape;
import ml.mypals.ryansrenderingkit.shape.model.ObjModelShape;
import ml.mypals.ryansrenderingkit.shape.model.ObjModelShapeOutline;
import ml.mypals.ryansrenderingkit.shape.round.FaceCircleShape;
import ml.mypals.ryansrenderingkit.shape.round.LineCircleShape;
import ml.mypals.ryansrenderingkit.shape.round.SphereShape;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static ml.mypals.ryansrenderingkit.RyansRenderingKit.LOGGER;
import static ml.mypals.ryansrenderingkit.utils.Helpers.generateUniqueId;

/**
 * Where shapes are added and removed; each shape goes to the layer it reports through {@link Shape#renderLayer()}.
 * Shapes are not thread-safe: add, remove and change them on the client (render) thread only; the methods here check it.
 * <pre>{@code
 * ShapeHandle box = ShapeRegistry.add(id("my_mod", "highlight"), boxShape);   // stays until removed
 * box.remove();
 * ShapeRegistry.addTransient(lineShape);                                     // drawn for one frame only
 * }</pre>
 */
public final class ShapeRegistry {
    private static final String SHAPE_ID_PREFIX = "shape";
    private static final String TRANSIENT_ID_PREFIX = "transient_shape";
    private static final Map<Class<? extends Shape>, RenderLayer> LAYERS = new ConcurrentHashMap<>();
    private static final Map<Identifier, Shape> ADDED = new HashMap<>();
    private static final Map<Identifier, Shape> TICKING = new LinkedHashMap<>();

    private ShapeRegistry() {
    }

    public static void registerDefaults() {
        register(BoxWireframeShape.class, RenderLayer.LINES);
        register(BoxFaceShape.class, RenderLayer.TRIANGLES);
        register(LineShape.class, RenderLayer.LINES);
        register(StripLineShape.class, RenderLayer.LINES);
        register(LineCircleShape.class, RenderLayer.LINES);
        register(FaceCircleShape.class, RenderLayer.TRIANGLES);
        register(SphereShape.class, RenderLayer.TRIANGLES);
        register(ObjModelShape.class, RenderLayer.TRIANGLES);
        register(ObjModelShapeOutline.class, RenderLayer.LINES);
        register(CylinderWireframeShape.class, RenderLayer.LINES);
        register(ConeWireframeShape.class, RenderLayer.LINES);
        register(CylinderShape.class, RenderLayer.TRIANGLES);
        register(ConeShape.class, RenderLayer.TRIANGLES);
        register(TextShape.class, RenderLayer.OBJECTS);
        register(BlockShape.class, RenderLayer.OBJECTS);
        register(ItemShape.class, RenderLayer.OBJECTS);
        register(EntityShape.class, RenderLayer.OBJECTS);
    }

    public static void register(Class<? extends Shape> shapeClass, RenderLayer layer) {
        LAYERS.put(shapeClass, layer);
    }

    /** The layer of the nearest registered class in the hierarchy, else one chosen from the shape's tags. */
    public static RenderLayer layerFor(Class<? extends Shape> shapeClass) {
        for (Class<?> c = shapeClass; c != null && Shape.class.isAssignableFrom(c); c = c.getSuperclass()) {
            RenderLayer layer = LAYERS.get(c);
            if (layer != null) {
                return layer;
            }
        }
        if (EmptyMesh.class.isAssignableFrom(shapeClass)) {
            return RenderLayer.OBJECTS;
        }
        if (DrawableLine.class.isAssignableFrom(shapeClass)) {
            return RenderLayer.LINES;
        }
        return RenderLayer.TRIANGLES;
    }

    public static ShapeHandle add(Identifier identifier, Shape shape) {
        requireClientThread();
        shape.setId(identifier);
        route(identifier, shape);
        track(identifier, shape);
        return new ShapeHandle(identifier, shape);
    }

    /** Adds a shape under a generated id; it stays until its handle is removed. */
    public static ShapeHandle add(Shape shape) {
        return add(generateUniqueId(SHAPE_ID_PREFIX), shape);
    }

    /** Adds a shape that is drawn once and then removed. Transient shapes cannot use the STATIC hint. */
    public static ShapeHandle addTransient(Shape shape) {
        requireClientThread();
        Identifier identifier = generateUniqueId(TRANSIENT_ID_PREFIX);
        shape.setId(identifier);
        shape.setTransient(true);
        route(identifier, shape);
        track(identifier, shape);
        return new ShapeHandle(identifier, shape);
    }

    private static void route(Identifier identifier, Shape shape) {
        remove(identifier);
        if (shape instanceof ExtractableShape extractable) {
            removeAll(identifier);
            extractable.addGroup(identifier);
            return;
        }
        RenderLayer layer = shape.renderLayer();
        if (layer.drawsOwnGeometry()) {
            ShapeManagers.NON_SHAPE_OBJECTS.addShape(identifier, shape);
        } else {
            bucket(layer).addShape(identifier, shape);
        }
    }

    private static void track(Identifier identifier, Shape shape) {
        ADDED.put(identifier, shape);
        if (shape.getTicker() != null) TICKING.put(identifier, shape);
    }

    /** Called by {@link Shape#setTicker} so an added shape starts or stops being ticked. */
    public static void tickerChanged(Shape shape) {
        Identifier id = shape.getId();
        if (id == null || ADDED.get(id) != shape) return;
        requireClientThread();
        if (shape.getTicker() != null) {
            TICKING.put(id, shape);
        } else {
            TICKING.remove(id);
        }
    }

    /** Runs the tickers of added shapes in the order they were added; a failing ticker is logged and skipped. */
    public static void tickShapes() {
        if (TICKING.isEmpty()) return;
        requireClientThread();
        List<Shape> shapes = new ArrayList<>(TICKING.values());
        for (Shape shape : shapes) {
            if (TICKING.get(shape.getId()) != shape) continue;
            try {
                shape.getTicker().accept(shape);
            } catch (RuntimeException e) {
                LOGGER.error("Ticker of shape {} failed", shape.getId(), e);
            }
        }
    }

    public static void remove(Identifier identifier) {
        requireClientThread();
        ADDED.remove(identifier);
        TICKING.remove(identifier);
        ShapeManagers.managers.forEach(manager -> manager.removeShape(identifier));
        ShapeManagers.emptyManagers.forEach(manager -> manager.removeShape(identifier));
    }

    /** Redraws the STATIC shape {@code identifier} where it now is on the next frame; see {@link Shape#refresh()}. */
    public static void refresh(Identifier identifier) {
        requireClientThread();
        ShapeManagers.managers.forEach(manager -> manager.refreshShape(identifier));
    }

    public static void removeAll(Identifier root) {
        requireClientThread();
        ADDED.keySet().removeIf(id -> isUnder(id, root));
        TICKING.keySet().removeIf(id -> isUnder(id, root));
        ShapeManagers.managers.forEach(manager -> manager.removeShapes(root));
        ShapeManagers.emptyManagers.forEach(manager -> manager.removeShapes(root));
    }

    /** Whether {@code id} is {@code root} itself or lies under it as {@code root/...}, in the same namespace. */
    static boolean isUnder(Identifier id, Identifier root) {
        if (!id.getNamespace().equals(root.getNamespace())) {
            return false;
        }
        String path = id.getPath();
        String rootPath = root.getPath();
        if (rootPath.isEmpty() || rootPath.endsWith("/")) {
            return path.startsWith(rootPath);
        }
        return path.equals(rootPath)
                || (path.length() > rootPath.length() && path.startsWith(rootPath) && path.charAt(rootPath.length()) == '/');
    }

    public static void syncTransforms() {
        requireClientThread();
        ShapeManagers.managers.forEach(ShapeManager::syncShapeTransform);
        ShapeManagers.emptyManagers.forEach(EmptyShapeManager::syncShapeTransform);
    }

    private static void requireClientThread() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft != null && !minecraft.isSameThread()) {
            throw new IllegalStateException("Shapes must be added, removed and changed on the client thread, not on "
                    + Thread.currentThread().getName());
        }
    }

    static ShapeManager bucket(RenderLayer layer) {
        if (layer == RenderLayer.LINES) return ShapeManagers.LINES_SHAPE_MANAGER;
        return ShapeManagers.TRIANGLES_SHAPE_MANAGER;
    }
}
