package ml.mypals.ryansrenderingkit.shapeManagers;

import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.ryansrenderingkit.builderManager.BuilderManager;
import ml.mypals.ryansrenderingkit.builderManager.BuilderManagers;
import ml.mypals.ryansrenderingkit.builderManager.EmptyBuilderManager;
import ml.mypals.ryansrenderingkit.render.FrameRenderer;
import ml.mypals.ryansrenderingkit.shape.Shape;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;


/**
 * The per-layer shape managers. New code adds and removes shapes with {@link ShapeRegistry} and renders
 * with {@link ml.mypals.ryansrenderingkit.render.FrameRenderer}; the methods here are kept for existing callers.
 */
public class ShapeManagers {
    /** @deprecated Ids starting with this make a shape one-frame; use {@link ShapeRegistry#addTransient}. */
    @Deprecated
    public static final String TEMP_HEADER = "temp_shape";
    public static ShapeManager LINES_SHAPE_MANAGER;
    public static ShapeManager TRIANGLES_SHAPE_MANAGER;
    public static EmptyShapeManager NON_SHAPE_OBJECTS;
    public static List<ShapeManager> managers = new ArrayList<>();
    public static List<EmptyShapeManager> emptyManagers = new ArrayList<>();

    public static void init() {
        LINES_SHAPE_MANAGER = register(BuilderManagers.LINES_BUILDER_MANAGER, "lines_shape_manager");
        TRIANGLES_SHAPE_MANAGER = register(BuilderManagers.TRIANGLES_BUILDER_MANAGER, "triangles_shape_manager");
        NON_SHAPE_OBJECTS = registerEmpty(BuilderManagers.NON_SHAPE_OBJECTS, "empty");
    }

    /** @deprecated Use {@link ml.mypals.ryansrenderingkit.render.FrameRenderer#render}. */
    @Deprecated
    public static void renderAll(PoseStack matrixStack, float tickDelta) {
        FrameRenderer.render(matrixStack, tickDelta);
    }

    public static ShapeManager register(BuilderManager builderManager, String id) {
        ShapeManager shapeManager = new ShapeManager(builderManager, id);
        managers.add(shapeManager);
        return shapeManager;
    }

    public static EmptyShapeManager registerEmpty(EmptyBuilderManager builderManager, String id) {
        EmptyShapeManager shapeManager = new EmptyShapeManager(builderManager, id);
        emptyManagers.add(shapeManager);
        return shapeManager;
    }

    /** @deprecated Use {@link ShapeRegistry#remove}. */
    @Deprecated
    public static void removeShape(Identifier identifier) {
        ShapeRegistry.remove(identifier);
    }

    /** @deprecated Use {@link ShapeRegistry#removeAll}. */
    @Deprecated
    public static void removeShapes(Identifier root) {
        ShapeRegistry.removeAll(root);
    }

    /** @deprecated Use {@link ShapeRegistry#add(Identifier, Shape)}. */
    @Deprecated
    public static void addShape(Identifier identifier, Shape shape) {
        ShapeRegistry.add(identifier, shape);
    }

    /** @deprecated Use {@link ShapeRegistry#syncTransforms}. */
    @Deprecated
    public static void syncShapeTransform() {
        ShapeRegistry.syncTransforms();
    }

    /** @deprecated Use {@link ShapeRegistry#addTransient}; this one-frame behaviour is what it always had. */
    @Deprecated
    public static void addShape(Shape shape) {
        ShapeRegistry.addTransient(shape);
    }
}
