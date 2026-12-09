package ml.mypals.ryansrenderingkit.builders.shapeBuilders;

import ml.mypals.ryansrenderingkit.utils.Compat;
import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.BlockShape;
import ml.mypals.ryansrenderingkit.transform.shapeTransformers.DefaultTransformer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class BlockShapeBuilder extends BaseBuilder<BlockShapeBuilder, DefaultTransformer> {

    private BlockState blockState = Blocks.AIR.defaultBlockState();
    private int light = Compat.FULL_BRIGHT;

    public BlockShapeBuilder block(BlockState blockState) {
        this.blockState = blockState;
        return this;
    }

    public BlockShapeBuilder light(int light) {
        this.light = light;
        return this;
    }

    /** @deprecated The hint is ignored; use {@link #build()}. */
    @Override
    @Deprecated
    public BlockShape build(RenderHint hint) {
        return build();
    }

    /** @deprecated The type is ignored; use {@link #build()}. */
    @Override
    @Deprecated
    public BlockShape build(Shape.RenderingType type) {
        return build();
    }

    public BlockShape build() {
        return withTicker(new BlockShape(
                getTransformer(),
                center,
                blockState,
                light));
    }

}