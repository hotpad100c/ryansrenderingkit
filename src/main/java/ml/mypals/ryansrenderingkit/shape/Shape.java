package ml.mypals.ryansrenderingkit.shape;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.collision.RayModelIntersection;
import ml.mypals.ryansrenderingkit.shapeManagers.ShapeManagers;
import ml.mypals.ryansrenderingkit.transform.shapeTransformers.DefaultTransformer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.*;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static ml.mypals.ryansrenderingkit.RyansRenderingKit.LOGGER;
import static ml.mypals.ryansrenderingkit.RyansRenderingKit.RENDER_PROFILER;
import static ml.mypals.ryansrenderingkit.shapeManagers.ShapeManagers.TEMP_HEADER;
import ml.mypals.ryansrenderingkit.era.Era;
import ml.mypals.ryansrenderingkit.render.FrameRenderer;
import ml.mypals.ryansrenderingkit.render.RenderLayer;
import ml.mypals.ryansrenderingkit.shapeManagers.ShapeRegistry;
import static ml.mypals.ryansrenderingkit.test.Debug.ENABLE_DEBUG;
import static ml.mypals.ryansrenderingkit.transform.shapeTransformers.DefaultTransformer.*;
import static ml.mypals.ryansrenderingkit.utils.Helpers.*;
public abstract class Shape {
    /** @deprecated Use {@link RenderHint}: IMMEDIATE and BATCH are {@link RenderHint#DYNAMIC}, BUFFERED is {@link RenderHint#STATIC}. */
    @Deprecated
    public enum RenderingType {
        IMMEDIATE, BATCH, BUFFERED;

        public RenderHint hint() {
            return this == BUFFERED ? RenderHint.STATIC : RenderHint.DYNAMIC;
        }
    }

    /** @deprecated Use {@code isTransient()}. */
    @Deprecated
    public boolean isTemp = false;
    /** @deprecated Use {@code getId()}. */
    @Deprecated
    public Identifier id;
    /** @deprecated Use {@link #renderHint()}. Not final only so the deprecated constructors and builders can keep the exact type they were given. */
    @Deprecated
    public RenderingType type;

    /** The layer this shape is drawn in; override to put a custom shape in another layer. */
    public RenderLayer renderLayer() {
        return ShapeRegistry.layerFor(getClass());
    }

    public RenderHint renderHint() {
        return type.hint();
    }

    /** Whether this shape is drawn on its own instead of in a batch; only shapes made with the deprecated IMMEDIATE type are. */
    public boolean drawnAlone() {
        return type == RenderingType.IMMEDIATE;
    }

    /** Makes {@code target} drawn the way {@code source} is, including the deprecated IMMEDIATE type. */
    protected static void drawLike(Shape source, Shape target) {
        target.type = source.type;
    }
    /** @deprecated Use {@code getTransformer()}. */
    @Deprecated
    public DefaultTransformer transformer;
    /** @deprecated Use {@code getTransformFunction()}. */
    @Deprecated
    public Consumer<DefaultTransformer> transformFunction;

    /** @deprecated Use {@code getParent()}. */
    @Deprecated
    public Shape parent;
    /** @deprecated Use {@code getChildren()}. */
    @Deprecated
    public List<Shape> children = new ArrayList<>();

    /** @deprecated Use {@code enabled() / enable() / disable()}. */
    @Deprecated
    public boolean enabled = true;
    /** @deprecated Use {@code getBaseColor() / setBaseColor()}. */
    @Deprecated
    public Color baseColor;
    /** @deprecated Use {@code isSeeThrough()}. */
    @Deprecated
    public boolean seeThrough;

    /** @deprecated Use {@code getModelVertexes(); subclasses keep filling it in generateRawGeometry}. */
    @Deprecated
    public List<Vec3> modelVertexes = new ArrayList<>();
    /** @deprecated Use {@code getIndexBuffer(); subclasses keep filling it in generateRawGeometry}. */
    @Deprecated
    public int[] indexBuffer = new int[0];
    /** @deprecated Use {@code putCustomData() / getCustomData() / removeCustomData()}. */
    @Deprecated
    public Map<String, Object> customData = new HashMap<>();

    private Consumer<Shape> ticker;
    private DrawScope drawScope;
    private boolean drawScopeFailed;

    public boolean isTransient() {
        return isTemp;
    }

    public void setTransient(boolean isTransient) {
        this.isTemp = isTransient;
    }

    public Identifier getId() {
        return id;
    }

    public DefaultTransformer getTransformer() {
        return transformer;
    }

    protected void setTransformer(DefaultTransformer transformer) {
        this.transformer = transformer;
    }

    public Consumer<DefaultTransformer> getTransformFunction() {
        return transformFunction;
    }

    public void setTransformFunction(Consumer<DefaultTransformer> transformFunction) {
        this.transformFunction = transformFunction;
    }

    public Consumer<Shape> getTicker() {
        return ticker;
    }

    /**
     * Runs {@code ticker} at the start of every client world tick while this shape is added, after last tick's
     * targets became the starting values, so targets it sets are interpolated over the tick; {@code null} stops it.
     * Shapes without a ticker are not ticked.
     */
    public void setTicker(Consumer<Shape> ticker) {
        this.ticker = ticker;
        ShapeRegistry.tickerChanged(this);
    }

    /** {@code null}, the default, when this shape is drawn together with vanilla's own objects. */
    public DrawScope getDrawScope() {
        return drawScope;
    }

    /**
     * Draws this shape on its own inside {@code scope}; {@code null} goes back to drawing it with vanilla's objects.
     *
     * @throws IllegalArgumentException for a shape made of lines or triangles, which {@link DrawScope} does not support
     */
    public void setDrawScope(DrawScope scope) {
        if (scope != null && !renderLayer().drawsOwnGeometry()) {
            throw new IllegalArgumentException(getClass().getName() + " is drawn in the " + renderLayer()
                    + " layer; only shapes in the " + RenderLayer.OBJECTS + " layer can have a DrawScope");
        }
        this.drawScope = scope;
        this.drawScopeFailed = false;
    }

    private void runDrawScope(DrawScope scope, Runnable draw) {
        try {
            scope.around(this, draw);
        } catch (RuntimeException e) {
            if (!drawScopeFailed) {
                drawScopeFailed = true;
                LOGGER.error("DrawScope of shape {} failed, skipping the shape; further failures are not logged", id, e);
            }
        }
    }

    public Shape getParent() {
        return parent;
    }

    public boolean isSeeThrough() {
        return seeThrough;
    }

    public List<Vec3> getModelVertexes() {
        return modelVertexes;
    }

    protected void setModelVertexes(List<Vec3> modelVertexes) {
        this.modelVertexes = modelVertexes;
    }

    public int[] getIndexBuffer() {
        return indexBuffer;
    }

    protected void setIndexBuffer(int[] indexBuffer) {
        this.indexBuffer = indexBuffer;
    }

    protected Shape(RenderHint hint, Consumer<DefaultTransformer> transform, Color color, Vec3 center, boolean seeThrough) {
        this(hint, color, seeThrough);
        this.transformer = new DefaultTransformer(this, center);
        this.transformFunction = transform;
    }

    protected Shape(RenderHint hint, Color color, boolean seeThrough) {
        this.type = hint == RenderHint.STATIC ? RenderingType.BUFFERED : RenderingType.BATCH;
        this.seeThrough = seeThrough;
        this.baseColor = color;
    }

    /** @deprecated Use {@link #Shape(RenderHint, Consumer, Color, Vec3, boolean)}. */
    @Deprecated
    protected Shape(RenderingType type, Consumer<DefaultTransformer> transform, Color color, Vec3 center, boolean seeThrough) {
        this(type.hint(), transform, color, center, seeThrough);
        this.type = type;
    }

    /** @deprecated Use {@link #Shape(RenderHint, Color, boolean)}. */
    @Deprecated
    protected Shape(RenderingType type, Color color, boolean seeThrough) {
        this(type.hint(), color, seeThrough);
        this.type = type;
    }

    public List<Shape> getChildren() {
        return this.children;
    }

    /**
     * Makes {@code shape} follow this shape's transforms. A child is still drawn only once it is added to
     * {@link ShapeRegistry} itself; removing (discarding) this shape removes its children too.
     */
    public void addChild(Shape shape) {
        shape.setParent(this);
    }

    /** Moves this shape under {@code parent} (or to the top with {@code null}); refuses a parent that would form a cycle. */
    public void setParent(Shape parent) {
        if (parent == this.parent) {
            return;
        }
        for (Shape ancestor = parent; ancestor != null; ancestor = ancestor.parent) {
            if (ancestor == this) {
                throw new IllegalArgumentException("Shape " + id + " cannot become a descendant of itself");
            }
        }
        if (this.parent != null) {
            this.parent.children.remove(this);
        }
        this.parent = parent;
        if (parent != null) {
            parent.children.add(this);
        }
    }

    /**
     * Redraws this shape and its STATIC children on the next frame, at their target values and in the region they
     * now fall in. The setters here and in the shape classes do this themselves; call it after changing the
     * transformer or the model's parameters directly. Only STATIC shapes need it, and calls within a frame cost
     * one rebuild.
     */
    public void refresh() {
        if (renderHint() == RenderHint.STATIC) {
            geometryChanged = true;
            if (id != null) ShapeRegistry.refresh(id);
        }
        for (Shape child : children) {
            child.refresh();
        }
    }

    public void setLocalPosition(Vec3 pos)          { transformer.setShapeLocalPivot(pos); refresh(); }
    public void setLocalRotation(Vector3f rot)       { transformer.setShapeLocalRotationDegrees(rot.x(), rot.y(), rot.z()); refresh(); }
    public void setLocalScale(Vec3 scale)            { transformer.setShapeLocalScale(scale); refresh(); }
    public void setWorldPosition(Vec3 pos)           { transformer.setShapeWorldPivot(pos); refresh(); }
    public void setWorldRotation(Vector3f rot)       { transformer.setShapeWorldRotationDegrees(rot.x(), rot.y(), rot.z()); refresh(); }
    public void setWorldScale(Vec3 scale)            { transformer.setShapeWorldScale(scale); refresh(); }
    public void setRenderPivot(Vec3 pos)             { transformer.setShapeMatrixPivot(pos); refresh(); }
    public void setRenderRotation(Vector3f rot)      { transformer.setShapeMatrixRotationDegrees(rot.x(), rot.y(), rot.z()); refresh(); }
    public void setRenderScale(Vec3 scale)           { transformer.setShapeMatrixScale(scale); refresh(); }

    public void forceSetLocalPosition(Vec3 pos)     { setLocalPosition(pos);   transformer.local.position.syncLastToTarget(); }
    public void forceSetLocalRotation(Vector3f rot)  { setLocalRotation(rot);   transformer.local.rotation.syncLastToTarget(); }
    public void forceSetLocalScale(Vec3 scale)       { setLocalScale(scale);    transformer.local.scale.syncLastToTarget(); }
    public void forceSetWorldPosition(Vec3 pos)      { setWorldPosition(pos);   transformer.world.position.syncLastToTarget(); }
    public void forceSetWorldRotation(Vector3f rot)  { setWorldRotation(rot);   transformer.world.rotation.syncLastToTarget(); }
    public void forceSetWorldScale(Vec3 scale)       { setWorldScale(scale);    transformer.world.scale.syncLastToTarget(); }
    public void forceSetRenderPivot(Vec3 pos)        { setRenderPivot(pos);     transformer.matrix.position.syncLastToTarget(); }
    public void forceSetRenderRotation(Vector3f rot) { setRenderRotation(rot);  transformer.matrix.rotation.syncLastToTarget(); }
    public void forceSetRenderScale(Vec3 scale)      { setRenderScale(scale);   transformer.matrix.scale.syncLastToTarget(); }

    protected abstract void generateRawGeometry(boolean lerp);

    // Geometry built from interpolated values must be rebuilt once more after the animation settles,
    // because asyncModelInfo() is already false by then.
    private boolean geometryBuiltMidAnimation = false;
    private boolean geometryChanged = false;

    private void refreshGeometryIfNeeded(boolean lerp) {
        boolean animating = transformer.asyncModelInfo();
        if (animating || geometryBuiltMidAnimation || geometryChanged) {
            geometryChanged = false;
            modelVertexes.clear();
            generateRawGeometry(lerp);
            geometryBuiltMidAnimation = animating && lerp;
        }
    }
    private void applyHierarchyTransforms(PoseStack poseStack, int flags) {
        if (parent != null) {
            parent.applyHierarchyTransforms(poseStack, flags);
        }
        transformer.applyTransformations(poseStack, true, flags);
    }

    public List<Vec3> getModel(boolean applyMatrixTransformer) {
        return getModel(applyMatrixTransformer, false);
    }

    public List<Vec3> getModel(boolean applyMatrixTransformer, boolean camSpace) {
        refreshGeometryIfNeeded(false);

        PoseStack poseStack = new PoseStack();
        int flags = WORLD | LOCAL | (camSpace ? CAMSPACE : 0) | (applyMatrixTransformer ? MATRIX : 0);
        applyHierarchyTransforms(poseStack, flags);

        Matrix4f matrix = convertToJomlIfNeeded(poseStack.last().pose());
        List<Vec3> transformed = new ArrayList<>(modelVertexes.size());
        Vector3f vec = new Vector3f();

        for (Vec3 local : modelVertexes) {
            vec.set((float) local.x, (float) local.y, (float) local.z);
            Era.BACKEND.transformPosition(vec, matrix);
            transformed.add(new Vec3(vec.x(), vec.y(), vec.z()));
        }

        return transformed;
    }

    public List<Shape> getHierarchy() {
        List<Shape> hierarchy = new ArrayList<>();
        Shape current = this;
        while (current != null) {
            hierarchy.add(current);
            current = current.parent;
        }
        return hierarchy;
    }

    public void beforeDraw(PoseStack matrixStack, float deltaTime) {
        beforeDraw(matrixStack, deltaTime, true);
    }

    public void beforeDraw(PoseStack matrixStack, float deltaTime, boolean camSpace) {
        transformer.updateTickDelta(deltaTime);

        RENDER_PROFILER.push("applyCustomTransformer");
        transformFunction.accept(transformer);
        RENDER_PROFILER.pop();

        refreshGeometryIfNeeded(true);

        applyHierarchyTransforms(matrixStack, WORLD | LOCAL | MATRIX | (camSpace ? CAMSPACE : 0));
    }

    public void drawShapeDebugInfo(PoseStack matrixStack, float deltaTime) {
        Era.BACKEND.shapeDebugDrawer().draw(matrixStack, worldPivots(), getModel(true, false));
    }

    /** World positions of this shape's world, local and matrix pivots, after its parents' transforms. */
    private Vec3[] worldPivots() {
        PoseStack stack = new PoseStack();
        transformer.applyHierarchy(stack, true, WORLD | LOCAL | MATRIX);
        Vec3[] pivots = new Vec3[3];
        pivots[0] = applyLayerAndGetOrigin(stack, transformer.world);
        pivots[1] = applyLayerAndGetOrigin(stack, transformer.local);
        pivots[2] = applyLayerAndGetOrigin(stack, transformer.matrix);
        return pivots;
    }

    private Vec3 applyLayerAndGetOrigin(PoseStack stack, ml.mypals.ryansrenderingkit.transform.shapeTransformers.TransformLayer layer) {
        transformer.applyLayer(stack, layer, true, false);
        Matrix4f pose = convertToJomlIfNeeded(stack.last().pose());
        return new Vec3(pose.m30(), pose.m31(), pose.m32());
    }

    public RayModelIntersection.HitResult isPlayerLookingAt() {
        return ShapePicking.isPlayerLookingAt(this);
    }

    public void draw(boolean inCamSpace, VertexBuilder builder, PoseStack matrixStack, float deltaTime) {
        if (!enabled) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        RENDER_PROFILER.push("pendingShouldDraw");
        boolean shouldDraw = enabled();
        RENDER_PROFILER.pop();

        if (FrameRenderer.debugInfoShown()) {
            drawShapeDebugInfo(matrixStack, deltaTime);
        }

        matrixStack.pushPose();

        RENDER_PROFILER.push("setUpShapeForDraw");
        beforeDraw(matrixStack, deltaTime, inCamSpace);
        builder.setPositionMatrix(convertToJomlIfNeeded(matrixStack.last().pose()));
        RENDER_PROFILER.pop();

        if (shouldDraw) {
            RENDER_PROFILER.push("drawShape");
            DrawScope scope = drawScope;
            if (scope == null) {
                drawInternal(builder);
            } else {
                Era.BACKEND.drawAlone(builder, () -> drawInternal(builder), draw -> runDrawScope(scope, draw));
            }
            RENDER_PROFILER.pop();
        }

        matrixStack.popPose();
    }

    public boolean enabled() {
        return enabled;
    }

    protected void drawInternal(VertexBuilder builder) {
        builder.putColor(baseColor);
        for (int i : indexBuffer) {
            builder.putVertex(modelVertexes.get(i));
        }
    }

    public void setBaseColor(Color color) { this.baseColor = color; refresh(); }
    public Color getBaseColor() { return this.baseColor; }
    public void disable() { this.enabled = false; refresh(); }
    public void enable() { this.enabled = true; refresh(); }

    public void setId(Identifier id) {
        this.id = id;
        this.isTemp = this.id.getPath().startsWith(TEMP_HEADER);
    }

    public void discard() {
        new ArrayList<>(children).forEach(Shape::discard);
        ShapeRegistry.remove(this.id);
    }

    public void syncLastToTarget() {
        transformer.syncLastToTarget();
    }

    public <T> void putCustomData(String key, T value) {
        customData.put(key, value);
    }

    @SuppressWarnings("unchecked")
    public <T> T getCustomData(String key, T def) {
        return (T) customData.getOrDefault(key, def);
    }

    public void removeCustomData(String key) {
        customData.remove(key);
    }
}