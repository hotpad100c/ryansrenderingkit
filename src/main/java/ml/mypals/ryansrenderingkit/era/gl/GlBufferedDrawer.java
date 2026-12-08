package ml.mypals.ryansrenderingkit.era.gl;

import ml.mypals.ryansrenderingkit.builders.vertexBuilders.BufferedVertexBuilder;
import ml.mypals.ryansrenderingkit.render.backend.BufferedDrawer;
import com.mojang.blaze3d.systems.RenderSystem;

import com.mojang.blaze3d.vertex.BufferUploader;
//? if <=1.18.2 {
/*import com.mojang.math.Vector3f;
*///?} else {
import com.mojang.math.Axis;
//?}
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexBuffer;

import ml.mypals.ryansrenderingkit.render.RenderMethod;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.function.Consumer;

import static ml.mypals.ryansrenderingkit.RyansRenderingKit.LOGGER;

public final class GlBufferedDrawer implements BufferedDrawer {
    private final BufferedVertexBuilder owner;
    private VertexBuffer vertexBuffer;
    private boolean isBuilding = false;

    private RenderMethod bufferedRenderMethod;

    public GlBufferedDrawer(BufferedVertexBuilder owner, RenderMethod renderMethod) {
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

        this.vertexBuffer = new VertexBuffer(
            //? if > 1.19.4 {
            /*VertexBuffer.Usage.DYNAMIC
            *///?}
            );

        owner.beginBuffer(renderMethod);
        this.bufferedRenderMethod = renderMethod;
        isBuilding = true;
    }

    @Override
    public void end(RenderMethod renderMethod) {

        if (!isBuilding || owner.getBufferBuilder().vertices == 0) {
            owner.getBufferBuilder()./*? if >1.18.2 {*/endOrDiscardIfEmpty()/*?} else {*//*endVertex()*//*?}*/;
            isBuilding = false;
            owner.clearBufferBuilder();
            close();
            return;
        }

        //? if > 1.18.2 {
        /*BufferBuilder.RenderedBuffer builtBuffer = owner.getBufferBuilder().end();
         *///?} else {
        //?}

        this.vertexBuffer.bind();

        //? if >1.18.2 {
        if (builtBuffer == null) {
        //?} else {
        /*if (owner.getBufferBuilder().vertices <= 0) {
        *///?}
            isBuilding = false;
            return;
        }

        //? if > 1.18.2 && < 1.21.5 {
        /*this.vertexBuffer.upload(builtBuffer);
         *///?} else {
        /*//Camera camera = Minecraft.getInstance().gameRenderer.mainCamera();
        //owner.getBufferBuilder().setQuadSortOrigin((float) camera.getPosition().x(), (float) camera.getPosition().y(), (float) camera.getPosition().z());
        owner.getBufferBuilder().end();
        this.vertexBuffer.upload(owner.getBufferBuilder());
        *///?}

        VertexBuffer.unbind();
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
        this.vertexBuffer.bind();

        RenderSystem.getModelViewStack().pushPose();

            Camera camera = Minecraft.getInstance().gameRenderer.mainCamera();
            RenderSystem.getModelViewStack().mulPose(/*? if <=1.18.2 {*/ /*Vector3f *//*?} else {*/Axis/*?}*/.XP.rotationDegrees(camera.getXRot()));
            RenderSystem.getModelViewStack().mulPose(/*? if <=1.18.2 {*/ /*Vector3f *//*?} else {*/Axis/*?}*/.YP.rotationDegrees(camera.getYRot() + 180.0F));
        RenderSystem.getModelViewStack().translate(
                (float) -cameraPos.x,
                (float) -cameraPos.y,
                (float) -cameraPos.z
        );

        RenderSystem.applyModelViewMatrix();

        owner.setUpRendererSystem(null);

        RenderSystem.setShader(bufferedRenderMethod.shader());
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        try {
            this.vertexBuffer.drawWithShader(
                    RenderSystem.getModelViewMatrix()
                    , RenderSystem.getProjectionMatrix(),
                    RenderSystem.getShader()
            );
        }catch (Exception e){
            LOGGER.error("Error while drawing buffered vertex builder:",e);
        }
        VertexBuffer.unbind();
        owner.restoreRendererSystem();

        RenderSystem.getModelViewStack().popPose();
        RenderSystem.applyModelViewMatrix();
    }
}