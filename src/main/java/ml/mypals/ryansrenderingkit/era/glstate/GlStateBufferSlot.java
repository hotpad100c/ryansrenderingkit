package ml.mypals.ryansrenderingkit.era.glstate;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tesselator;
import ml.mypals.ryansrenderingkit.compat.BufferSlot;
import ml.mypals.ryansrenderingkit.render.RenderMethod;

public final class GlStateBufferSlot implements BufferSlot {

    @Override
    public BufferBuilder begin(RenderMethod renderMethod) {
        BufferBuilder builder = Tesselator.getInstance().getBuilder();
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
