package ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn;

import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.era.Era;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.basics.tags.EmptyMesh;
import ml.mypals.ryansrenderingkit.transform.shapeTransformers.DefaultTransformer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.awt.*;
import java.util.function.Consumer;

public class EntityShape extends Shape implements EmptyMesh {

    public Entity entity;
    public int light;
    private long lastTickedGameTime = Long.MIN_VALUE;

    public EntityShape(
            Consumer<DefaultTransformer> transform,
            Vec3 center, Entity entity, int light) {
        super(RenderHint.DYNAMIC, transform, Color.white, center, false);
        this.entity = entity;
        this.light = light;
        getTransformer().setShapeWorldPivot(center);
        generateRawGeometry(false);
        syncLastToTarget();
    }

    @Override
    protected void generateRawGeometry(boolean lerp) {
        float w = entity.getBbWidth() / 2;
        float h = entity.getBbHeight();

        getModelVertexes().add(new Vec3(-w, 0, -w));
        getModelVertexes().add(new Vec3(+w, 0, -w));
        getModelVertexes().add(new Vec3(+w, +h, -w));
        getModelVertexes().add(new Vec3(-w, +h, -w));
        getModelVertexes().add(new Vec3(-w, 0, +w));
        getModelVertexes().add(new Vec3(+w, 0, +w));
        getModelVertexes().add(new Vec3(+w, +h, +w));
        getModelVertexes().add(new Vec3(-w, +h, +w));

        setIndexBuffer(new int[]{
                0, 1, 2, 2, 3, 0,
                4, 6, 5, 6, 4, 7,
                0, 4, 1, 1, 4, 5,
                3, 2, 6, 6, 7, 3,
                0, 3, 4, 4, 3, 7,
                1, 5, 2, 2, 5, 6
        });

    }

    // Entities that live in the level are already ticked by it; ticking them here too would double their speed.
    private void tickOncePerGameTick(Minecraft mc) {
        if (mc.level == null || mc.level.getEntity(entity.getId()) == entity) return;
        long gameTime = mc.level.getGameTime();
        if (gameTime == lastTickedGameTime) return;
        lastTickedGameTime = gameTime;
        entity.tick();
    }

    @Override
    protected void drawInternal(VertexBuilder builder) {
        tickOncePerGameTick(Minecraft.getInstance());
        Era.BACKEND.entityRenderer().draw(this, builder);
    }

    @Override
    public boolean enabled() {
        return super.enabled();
    }
}