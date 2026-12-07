package ml.mypals.ryansrenderingkit.compat;

import ml.mypals.ryansrenderingkit.era.Era;

public final class Compat {
    private Compat() {
    }

    public static ConsumerVertexSink vertexSink() {
        return Era.BACKEND.newVertexSink();
    }

    public static BufferSlot bufferSlot() {
        return Era.BACKEND.newBufferSlot();
    }

    public static void setUpRenderSystem(boolean seeThrough) {
        Era.BACKEND.setUpRenderSystem(seeThrough);
    }

    public static void restoreRenderSystem() {
        Era.BACKEND.restoreRenderSystem();
    }
}
