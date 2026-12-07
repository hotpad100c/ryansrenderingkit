package ml.mypals.ryansrenderingkit.era.pipeline;

import ml.mypals.ryansrenderingkit.compat.BufferSlot;

import com.mojang.blaze3d.vertex.BufferBuilder;

import com.mojang.blaze3d.vertex.Tesselator;
import ml.mypals.ryansrenderingkit.render.RenderMethod;

public final class PipelineBufferSlot implements BufferSlot {

    @Override
    public BufferBuilder begin(RenderMethod renderMethod) {
        return Tesselator.getInstance().begin(renderMethod.mode(), renderMethod.format());
    }

    @Override
    public void close() {
    }
}
