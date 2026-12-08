package ml.mypals.ryansrenderingkit.era.glstate;

import com.mojang.blaze3d.vertex.BufferBuilder;
import ml.mypals.ryansrenderingkit.compat.BufferSlot;
import ml.mypals.ryansrenderingkit.render.RenderMethod;

public final class GlStateBufferSlot implements BufferSlot {
    // Shapes batch here rather than on the Tesselator, which 1.14's block, entity and text renderers use mid-batch.
    static final BufferBuilder BUILDER = new BufferBuilder(2097152);

    @Override
    public BufferBuilder begin(RenderMethod renderMethod) {
        BufferBuilder builder = BUILDER;
        if (builder.building) {
            return builder;
        }
        builder.begin(renderMethod.mode(), renderMethod.format());
        return builder;
    }

    @Override
    public void close() {
    }
}
