package ml.mypals.ryansrenderingkit.compat;

import com.mojang.blaze3d.vertex.VertexConsumer;

public interface ConsumerVertexSink extends VertexSink {
    ConsumerVertexSink target(VertexConsumer target);
}
