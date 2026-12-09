package ml.mypals.ryansrenderingkit.builders.shapeBuilders;

import ml.mypals.ryansrenderingkit.utils.Compat;
import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.EntityShape;
import ml.mypals.ryansrenderingkit.transform.shapeTransformers.DefaultTransformer;
import net.minecraft.world.entity.Entity;

public class EntityShapeBuilder extends BaseBuilder<EntityShapeBuilder, DefaultTransformer> {

    private Entity entity;
    private int light = Compat.FULL_BRIGHT;

    public EntityShapeBuilder entity(Entity entity) {
        this.entity = entity;
        return this;
    }

    public EntityShapeBuilder light(int light) {
        this.light = light;
        return this;
    }

    /** @deprecated The hint is ignored; use {@link #build()}. */
    @Override
    @Deprecated
    public EntityShape build(RenderHint hint) {
        return build();
    }

    /** @deprecated The type is ignored; use {@link #build()}. */
    @Override
    @Deprecated
    public EntityShape build(Shape.RenderingType type) {
        return build();
    }

    public EntityShape build() {
        return withTicker(new EntityShape(
                getTransformer(),
                center,
                entity,
                light
        ));
    }

}