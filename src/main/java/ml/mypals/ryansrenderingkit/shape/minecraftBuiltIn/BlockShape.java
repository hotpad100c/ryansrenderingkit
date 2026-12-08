package ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn;

import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.era.Era;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.basics.tags.EmptyMesh;
import ml.mypals.ryansrenderingkit.transform.shapeTransformers.DefaultTransformer;
//?if<26.1{
/*import net.minecraft.client.renderer.block.model.BakedQuad;
*///?}else{
import net.minecraft.client.resources.model.geometry.BakedQuad;
//?}
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class BlockShape extends Shape implements EmptyMesh {

    public BlockState blockState;
    public int light;

    public BlockShape(
            Consumer<DefaultTransformer> transform,
            Vec3 center, BlockState block, int light) {
        super(RenderHint.DYNAMIC, transform, Color.white, center, false);
        this.blockState = block;
        this.light = light;
        getTransformer().setShapeWorldPivot(center);
        generateRawGeometry(false);
        syncLastToTarget();
    }

    /** Public so the version backends can fill in the block's geometry. */
    @Override
    public void setIndexBuffer(int[] indexBuffer) {
        super.setIndexBuffer(indexBuffer);
    }

    @Override
    protected void generateRawGeometry(boolean lerp) {
        Era.BACKEND.blockRenderer().buildGeometry(this);
    }

    public static List<Vec3> decodeQuad(BakedQuad quad) {
        List<Vec3> result = new ArrayList<>(4);
        //? if <1.21.11 {

            /*//? if >=1.21.5 {
            int[] v = quad.vertices();
            //?} else {
            /^int[] v = quad.getVertices();
            ^///?}
            int stride = 8;
            int count = v.length / stride;
            for (int i = 0; i < count; i++) {
                int base = i * stride;
                float x = Float.intBitsToFloat(v[base]);
                float y = Float.intBitsToFloat(v[base + 1]);
                float z = Float.intBitsToFloat(v[base + 2]);
                result.add(new Vec3(x, y, z));
            }
        *///?} else {
        for (int i = 0;i<4;i++){
            float x = quad.position(i).x();
            float y = quad.position(i).y();
            float z = quad.position(i).z();
            result.add(new Vec3(x, y, z));
        }
        //?}
        return result;
    }

    @Override
    protected void drawInternal(VertexBuilder builder) {
        Era.BACKEND.blockRenderer().draw(this, builder);
    }

    @Override
    public boolean enabled() {
        return blockState.getRenderShape() != RenderShape.INVISIBLE && super.enabled();
    }
}