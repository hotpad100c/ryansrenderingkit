package ml.mypals.ryansrenderingkit.shapeManagers;

import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.BufferedVertexBuilder;
import ml.mypals.ryansrenderingkit.render.DepthOrder;
import ml.mypals.ryansrenderingkit.render.RenderMethod;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.transform.shapeTransformers.DefaultTransformer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import static ml.mypals.ryansrenderingkit.RyansRenderingKit.LOGGER;

/**
 * STATIC shapes grouped into cubes of {@value #REGION_SIZE} blocks, each with its own GPU buffers, so a change
 * rebuilds only the region it falls in. Vertices are stored relative to the region's corner.
 */
final class BufferedRegions {
    static final int REGION_SIZE = 64;

    private static final class Key {
        final int x;
        final int y;
        final int z;

        Key(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Key k && k.x == x && k.y == y && k.z == z;
        }

        @Override
        public int hashCode() {
            return (x * 31 + y) * 31 + z;
        }

        static Key of(Vec3 pos) {
            return new Key(Math.floorDiv((int) Math.floor(pos.x), REGION_SIZE),
                    Math.floorDiv((int) Math.floor(pos.y), REGION_SIZE),
                    Math.floorDiv((int) Math.floor(pos.z), REGION_SIZE));
        }

        Vec3 corner() {
            return new Vec3((double) x * REGION_SIZE, (double) y * REGION_SIZE, (double) z * REGION_SIZE);
        }
    }

    private final class Region {
        final Vec3 corner;
        final Map<Identifier, Shape> normal = new LinkedHashMap<>();
        final Map<Identifier, Shape> seeThrough = new LinkedHashMap<>();
        BufferedVertexBuilder normalBuilder;
        BufferedVertexBuilder seeThroughBuilder;
        boolean normalDirty;
        boolean seeThroughDirty;

        Region(Key key) {
            this.corner = key.corner();
        }

        boolean isEmpty() {
            return normal.isEmpty() && seeThrough.isEmpty();
        }

        void remove(Identifier id) {
            if (normal.remove(id) != null) normalDirty = true;
            if (seeThrough.remove(id) != null) seeThroughDirty = true;
        }

        void rebuild() {
            if (normalDirty) {
                normalDirty = false;
                normalBuilder = rebuild(normalBuilder, normal, false);
            }
            if (seeThroughDirty) {
                seeThroughDirty = false;
                seeThroughBuilder = rebuild(seeThroughBuilder, seeThrough, true);
            }
        }

        private BufferedVertexBuilder rebuild(BufferedVertexBuilder builder, Map<Identifier, Shape> shapes, boolean seeThroughShapes) {
            if (shapes.isEmpty()) {
                if (builder != null) builder.close();
                return null;
            }
            BufferedVertexBuilder target = builder != null ? builder : new BufferedVertexBuilder(new Matrix4f(), seeThroughShapes, renderMethod);
            List<Shape> ordered = DepthOrder.farthestFirst(shapes.values(), DepthOrder.cameraPosition());
            try {
                DefaultTransformer.withRenderOrigin(corner, () -> target.rebuild(renderMethod, corner, b -> {
                    for (Shape shape : ordered) {
                        shape.draw(true, b, new PoseStack(), 1);
                    }
                }));
            } catch (Exception e) {
                LOGGER.error("Error rebuilding buffered region at {} (manager={})", corner, managerId, e);
            }
            return target;
        }

        void close() {
            if (normalBuilder != null) normalBuilder.close();
            if (seeThroughBuilder != null) seeThroughBuilder.close();
        }
    }

    private final String managerId;
    private final RenderMethod renderMethod;
    private final Map<Key, Region> regions = new HashMap<>();
    private final Map<Identifier, Key> regionOf = new HashMap<>();

    BufferedRegions(String managerId, RenderMethod renderMethod) {
        this.managerId = managerId;
        this.renderMethod = renderMethod;
    }

    void add(Identifier id, Shape shape) {
        remove(id);
        Key key = Key.of(shape.getTransformer().getWorldPivot());
        Region region = regions.computeIfAbsent(key, Region::new);
        if (shape.isSeeThrough()) {
            region.seeThrough.put(id, shape);
            region.seeThroughDirty = true;
        } else {
            region.normal.put(id, shape);
            region.normalDirty = true;
        }
        regionOf.put(id, key);
    }

    void remove(Identifier id) {
        Key key = regionOf.remove(id);
        if (key != null) {
            Region region = regions.get(key);
            if (region != null) region.remove(id);
        }
    }

    void removeIf(Predicate<Identifier> matches) {
        List<Identifier> ids = new ArrayList<>();
        for (Identifier id : regionOf.keySet()) {
            if (matches.test(id)) ids.add(id);
        }
        ids.forEach(this::remove);
    }

    void rebuildDirty() {
        Iterator<Region> it = regions.values().iterator();
        while (it.hasNext()) {
            Region region = it.next();
            region.rebuild();
            if (region.isEmpty()) {
                region.close();
                it.remove();
            }
        }
    }

    void draw() {
        if (regions.isEmpty()) return;
        Vec3 camera = DepthOrder.cameraPosition();
        List<Region> ordered = new ArrayList<>(regions.values());
        ordered.sort((a, b) -> Double.compare(center(b).distanceToSqr(camera), center(a).distanceToSqr(camera)));
        for (Region region : ordered) {
            if (region.seeThroughBuilder != null) region.seeThroughBuilder.draw(camera);
        }
        for (Region region : ordered) {
            if (region.normalBuilder != null) region.normalBuilder.draw(camera);
        }
    }

    private static Vec3 center(Region region) {
        double half = REGION_SIZE / 2.0;
        return region.corner.add(half, half, half);
    }
}
