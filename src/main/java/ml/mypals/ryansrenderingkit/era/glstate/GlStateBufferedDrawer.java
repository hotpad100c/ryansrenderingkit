package ml.mypals.ryansrenderingkit.era.glstate;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexBuffer;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.BufferedVertexBuilder;
import ml.mypals.ryansrenderingkit.render.RenderMethod;
import ml.mypals.ryansrenderingkit.render.backend.BufferedDrawer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.opengl.GL11;

import static ml.mypals.ryansrenderingkit.RyansRenderingKit.LOGGER;

public final class GlStateBufferedDrawer implements BufferedDrawer {
    private final BufferedVertexBuilder owner;
    private VertexBuffer vertexBuffer;
    private boolean isBuilding = false;
    private RenderMethod bufferedRenderMethod;

    public GlStateBufferedDrawer(BufferedVertexBuilder owner, RenderMethod renderMethod) {
        this.owner = owner;
        this.bufferedRenderMethod = renderMethod;
    }

    @Override
    public boolean isBuilding() {
        return isBuilding;
    }

    @Override
    public void start(RenderMethod renderMethod) {
        if (this.vertexBuffer != null) {
            close();
        }
        this.vertexBuffer = new VertexBuffer(renderMethod.format());
        owner.beginBuffer(renderMethod);
        this.bufferedRenderMethod = renderMethod;
        isBuilding = true;
    }

    @Override
    public void end(RenderMethod renderMethod) {
        BufferBuilder bufferBuilder = owner.getBufferBuilder();
        if (!isBuilding || bufferBuilder == null || bufferBuilder.getVertexCount() == 0) {
            GlStateBackend.discard(owner);
            isBuilding = false;
            close();
            return;
        }
        if (renderMethod.mode() == GL11.GL_TRIANGLES) {
            // world-space vertices, sorted once for where the camera is when the buffer is built
            Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
            GlStateTriangleSorter.sortBackToFront(bufferBuilder, renderMethod.format(), (float) camera.x, (float) camera.y, (float) camera.z);
        }
        bufferBuilder.end();
        bufferBuilder.clear();
        this.vertexBuffer.upload(bufferBuilder.getBuffer());
        isBuilding = false;
        owner.clearBufferBuilder();
    }

    @Override
    public void close() {
        if (vertexBuffer != null) {
            vertexBuffer.delete();
            vertexBuffer = null;
        }
        isBuilding = false;
    }

    // The GL model-view matrix already holds the camera rotation on 1.14; only the camera position is applied here.
    @Override
    public void draw(Vec3 cameraPos) {
        if (vertexBuffer == null || bufferedRenderMethod == null) {
            return;
        }
        owner.setUpRendererSystem(null);
        GlStateManager.pushMatrix();
        try {
            GL11.glTranslated(-cameraPos.x, -cameraPos.y, -cameraPos.z);
            vertexBuffer.bind();
            GlStateClientState.setup(bufferedRenderMethod.format());
            vertexBuffer.draw(bufferedRenderMethod.mode());
        } catch (Exception e) {
            LOGGER.error("Error while drawing buffered vertex builder:", e);
        } finally {
            VertexBuffer.unbind();
            GlStateClientState.clear();
            GlStateManager.popMatrix();
        }
        owner.restoreRendererSystem();
    }
}
