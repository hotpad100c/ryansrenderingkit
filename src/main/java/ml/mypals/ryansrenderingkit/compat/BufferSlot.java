package ml.mypals.ryansrenderingkit.compat;

import com.mojang.blaze3d.vertex.BufferBuilder;
import ml.mypals.ryansrenderingkit.render.RenderMethod;

public interface BufferSlot extends AutoCloseable {
    BufferBuilder begin(RenderMethod renderMethod);

    @Override
    void close();
}
