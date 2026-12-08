package ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn;

import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.era.Era;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.basics.tags.EmptyMesh;
import ml.mypals.ryansrenderingkit.transform.shapeTransformers.DefaultTransformer;
//? if > 1.18.2 {
import net.minecraft.world.item.ItemDisplayContext;
//?} else {
/*import net.minecraft.client.renderer.block.model.ItemTransforms;
*///?}
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.awt.*;
import java.util.function.Consumer;

public class ItemShape extends Shape implements EmptyMesh {


    public int light;
    public ItemStack item;

    //? if >1.18.2 {
    public ItemDisplayContext itemDisplayContext = ItemDisplayContext.FIXED;
    //?} else {
    /*public ItemTransforms.TransformType itemDisplayContext = ItemTransforms.TransformType.FIXED;
    *///?}

    public ItemShape(
            Consumer<DefaultTransformer> transform,
            Vec3 center, ItemStack item,/*? if >1.18.2 {*/ ItemDisplayContext/*?} else {*//*ItemTransforms.TransformType*//*?}*/ itemDisplayContext, int light) {
        super(RenderHint.DYNAMIC, transform, Color.white, center, false);
        this.item = item;
        getTransformer().setShapeWorldPivot(center);
        this.itemDisplayContext = itemDisplayContext;
        this.light = light;
        generateRawGeometry(false);
        syncLastToTarget();
    }

    @Override
    protected void generateRawGeometry(boolean lerp) {
        float w = ItemEntity.DEFAULT_BB_HEIGHT / 32;
        float h = ItemEntity.DEFAULT_BB_HEIGHT / 32;

        getModelVertexes().add(new Vec3(-w, -h, -w));
        getModelVertexes().add(new Vec3(+w, -h, -w));
        getModelVertexes().add(new Vec3(+w, +h, -w));
        getModelVertexes().add(new Vec3(-w, +h, -w));
        getModelVertexes().add(new Vec3(-w, -h, +w));
        getModelVertexes().add(new Vec3(+w, -h, +w));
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

    @Override
    protected void drawInternal(VertexBuilder builder) {
        Era.BACKEND.itemRenderer().draw(this, builder);
    }

}