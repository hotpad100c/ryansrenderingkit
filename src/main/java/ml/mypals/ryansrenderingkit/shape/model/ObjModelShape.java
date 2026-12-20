package ml.mypals.ryansrenderingkit.shape.model;

import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.era.Era;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.transform.shapeTransformers.DefaultTransformer;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.phys.Vec3;

import java.awt.*;
import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import static ml.mypals.ryansrenderingkit.RyansRenderingKit.LOGGER;

public class ObjModelShape extends Shape {

    public Vec3 modelCenter = Vec3.ZERO;
    public SimpleOBJModel model;

    public ObjModelShape(RenderHint hint,
                         Consumer<DefaultTransformer> transform,
                         Identifier resourceLocation,
                         Vec3 center,
                         Color color) {
        this(hint, transform, resourceLocation, center, color, false);
    }

    /** @deprecated Use the constructor that takes a {@link RenderHint}. */
    @Deprecated
    public ObjModelShape(RenderingType type,
                         Consumer<DefaultTransformer> transform,
                         Identifier resourceLocation,
                         Vec3 center,
                         Color color) {
        this(type.hint(), transform, resourceLocation, center, color);
        this.type = type;
    }


    protected ObjModelShape(RenderHint hint, Color color, boolean seeThrough) {
        super(hint, color, seeThrough);
    }

    /** @deprecated Use the constructor that takes a {@link RenderHint}. */
    @Deprecated
    protected ObjModelShape(RenderingType type, Color color, boolean seeThrough) {
        this(type.hint(), color, seeThrough);
        this.type = type;
    }

    public ObjModelShape(RenderHint hint,
                         Consumer<DefaultTransformer> transform,
                         Identifier resourceLocation,
                         Vec3 center,
                         Color color,
                         boolean seeThrough) {
        super(hint, transform, color, center, seeThrough);
        try {
            loadOBJ(resourceLocation);
        } catch (IOException e) {
            LOGGER.error("Failed to load OBJ model {}", resourceLocation, e);
        }


        getTransformer().setShapeWorldPivot(center);

        syncLastToTarget();
        generateRawGeometry(false);
    }

    /** @deprecated Use the constructor that takes a {@link RenderHint}. */
    @Deprecated
    public ObjModelShape(RenderingType type,
                         Consumer<DefaultTransformer> transform,
                         Identifier resourceLocation,
                         Vec3 center,
                         Color color,
                         boolean seeThrough) {
        this(type.hint(), transform, resourceLocation, center, color, seeThrough);
        this.type = type;
    }

    public static class SimpleOBJModel {
        public final ArrayList<Vec3> vertices = new ArrayList<>();
        public final ArrayList<int[]> faces = new ArrayList<>();
    }

    private static InputStream open(ResourceManager manager, Identifier location) throws IOException {
        try {
            Optional<InputStream> resource = Era.BACKEND.openResource(manager, location);
            if (resource.isPresent()) return resource.get();
        } catch (FileNotFoundException ignored) {
        }
        // Without Fabric API, assets inside mod jars are not in the resource manager.
        String path = "/assets/" + location.getNamespace() + "/" + location.getPath();
        InputStream bundled = ObjModelShape.class.getResourceAsStream(path);
        if (bundled == null) throw new FileNotFoundException(location.toString());
        return bundled;
    }

    public void loadOBJ(Identifier location) throws IOException {
        ResourceManager manager = Minecraft.getInstance().getResourceManager();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(open(manager, location)))) {
            SimpleOBJModel m = new SimpleOBJModel();
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                String[] parts = line.split("\\s+");
                switch (parts[0]) {
                    case "v" -> {
                        double x = Double.parseDouble(parts[1]);
                        double y = Double.parseDouble(parts[2]);
                        double z = Double.parseDouble(parts[3]);
                        m.vertices.add(new Vec3(x, y, z));
                    }
                    case "f" -> {
                        int[] faceIndices = new int[parts.length - 1];
                        for (int i = 1; i < parts.length; i++) {
                            String[] vParts = parts[i].split("/");
                            faceIndices[i - 1] = Integer.parseInt(vParts[0]) - 1;
                        }
                        m.faces.add(faceIndices);
                    }
                }
            }

            this.model = m;
        }

    }


    public Vec3 calculateShapeCenterPos() {
        if (model == null || model.vertices.isEmpty()) return Vec3.ZERO;

        Vec3 min = new Vec3(Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE);
        Vec3 max = new Vec3(-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE);

        for (Vec3 v : model.vertices) {
            min = new Vec3(Math.min(min.x, v.x), Math.min(min.y, v.y), Math.min(min.z, v.z));
            max = new Vec3(Math.max(max.x, v.x), Math.max(max.y, v.y), Math.max(max.z, v.z));
        }

        this.modelCenter = new Vec3(
                (min.x + max.x) / 2,
                (min.y + max.y) / 2,
                (min.z + max.z) / 2
        );

        return modelCenter;
    }

    @Override
    protected void generateRawGeometry(boolean lerp) {
        getModelVertexes().clear();
        if (model == null) return;

        getModelVertexes().addAll(model.vertices);

        List<Integer> indices = new ArrayList<>();
        for (int[] face : model.faces) {
            if (face.length < 3) continue;
            for (int i = 1; i < face.length - 1; i++) {
                indices.add(face[0]);
                indices.add(face[i]);
                indices.add(face[i + 1]);
            }
        }

        setIndexBuffer(indices.stream().mapToInt(i -> i).toArray());
    }

    @Override
    protected void drawInternal(VertexBuilder builder) {
        if (getModelVertexes().isEmpty() || getIndexBuffer() == null || getIndexBuffer().length < 3)
            return;

        builder.putColor(getBaseColor());

        for (int i = 0; i < getIndexBuffer().length; i += 3) {
            Vec3 v0 = getModelVertexes().get(getIndexBuffer()[i]);
            Vec3 v1 = getModelVertexes().get(getIndexBuffer()[i + 1]);
            Vec3 v2 = getModelVertexes().get(getIndexBuffer()[i + 2]);

            builder.putVertex(v0);
            builder.putVertex(v1);
            builder.putVertex(v2);
        }
    }
}

