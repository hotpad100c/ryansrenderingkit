package ml.mypals.ryansrenderingkit.era.legacy;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.BufferedVertexBuilder;
import ml.mypals.ryansrenderingkit.render.RenderMethod;
import ml.mypals.ryansrenderingkit.render.backend.BufferedDrawer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.opengl.GL11;

import static ml.mypals.ryansrenderingkit.RyansRenderingKit.LOGGER;

public final class LegacyBufferedDrawer implements BufferedDrawer {
    private final BufferedVertexBuilder owner;
    private VertexBuffer vertexBuffer;
    private boolean isBuilding = false;
    private RenderMethod bufferedRenderMethod;

    public LegacyBufferedDrawer(BufferedVertexBuilder owner, RenderMethod renderMethod) {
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
        if (!isBuilding || bufferBuilder == null || bufferBuilder.vertices == 0) {
            LegacyBackend.discard(owner);
            isBuilding = false;
            close();
            return;
        }
        if (renderMethod.mode() == GL11.GL_TRIANGLES) {
            // world-space vertices, sorted once for where the camera is when the buffer is built
            Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
            LegacyTriangleSorter.sortBackToFront(bufferBuilder, renderMethod.format(), (float) camera.x, (float) camera.y, (float) camera.z);
        }
        bufferBuilder.end();
        this.vertexBuffer.upload(bufferBuilder);
        isBuilding = false;
        owner.clearBufferBuilder();
    }

    @Override
    public void close() {
        if (vertexBuffer != null) {
            vertexBuffer.close();
            vertexBuffer = null;
        }
        isBuilding = false;
    }

    @Override
    public void draw(Vec3 cameraPos) {
        if (vertexBuffer == null || bufferedRenderMethod == null) {
            return;
        }
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        Matrix4f view = new Matrix4f(Vector3f.XP.rotationDegrees(camera.getXRot()));
        view.multiply(Vector3f.YP.rotationDegrees(camera.getYRot() + 180.0F));
        view.multiply(Matrix4f.createTranslateMatrix((float) -cameraPos.x, (float) -cameraPos.y, (float) -cameraPos.z));

        owner.setUpRendererSystem(null);
        try {
            vertexBuffer.bind();
            bufferedRenderMethod.format().setupBufferState(0L);
            vertexBuffer.draw(view, bufferedRenderMethod.mode());
        } catch (Exception e) {
            LOGGER.error("Error while drawing buffered vertex builder:", e);
        } finally {
            VertexBuffer.unbind();
            bufferedRenderMethod.format().clearBufferState();
        }
        owner.restoreRendererSystem();
    }
}
