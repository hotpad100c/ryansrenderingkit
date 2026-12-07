package ml.mypals.ryansrenderingkit.era.gl;

import ml.mypals.ryansrenderingkit.compat.BufferSlot;

import com.mojang.blaze3d.vertex.BufferBuilder;

import com.mojang.blaze3d.vertex.Tesselator;
import ml.mypals.ryansrenderingkit.render.RenderMethod;

public final class GlBufferSlot implements BufferSlot {

    @Override
    public BufferBuilder begin(RenderMethod renderMethod) {
        BufferBuilder builder = Tesselator.getInstance().getBuilder();
        //? if <=1.18.2 {
        /*if (builder.building()) {
            return builder;
        }
        *///?}
        builder.begin(renderMethod.mode(), renderMethod.format());
        return builder;
    }

    @Override
    public void close() {
    }
}
