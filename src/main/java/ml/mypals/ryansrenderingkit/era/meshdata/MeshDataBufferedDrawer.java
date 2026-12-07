package ml.mypals.ryansrenderingkit.era.meshdata;

import ml.mypals.ryansrenderingkit.builders.vertexBuilders.BufferedVertexBuilder;
import ml.mypals.ryansrenderingkit.render.backend.BufferedDrawer;
import com.mojang.blaze3d.systems.RenderSystem;

//? if >1.20.6 {

import com.mojang.blaze3d.systems.*;
import com.mojang.blaze3d.vertex.*;
    //? if < 1.21.5 {
    /*import ml.mypals.ryansrenderingkit.era.meshdata.MeshDataExt;
    *///?}
//?} else {
/*import com.mojang.blaze3d.vertex.BufferUploader;
//? if <=1.18.2 {
/^import com.mojang.math.Vector3f;
^///?} else {
import com.mojang.math.Axis;
//?}
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
*///?}

//? if >1.21.1 && <1.21.6 {
/*import com.mojang.blaze3d.buffers.BufferType;
import com.mojang.blaze3d.buffers.BufferUsage;
*///?}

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

public final class MeshDataBufferedDrawer implements BufferedDrawer {
    private final BufferedVertexBuilder owner;
    private VertexBuffer vertexBuffer;
    private boolean isBuilding = false;

    private RenderMethod bufferedRenderMethod;

    public MeshDataBufferedDrawer(BufferedVertexBuilder owner, RenderMethod renderMethod) {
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
            //? if >1.21.1 {
            BufferUsage.DYNAMIC_WRITE
            //?} else if > 1.19.4 {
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
            //? if <= 1.20.6 {
            /*owner.getBufferBuilder()./^? if >1.18.2 {^/endOrDiscardIfEmpty()/^?} else {^//^endVertex()^//^?}^/;
            *///?}
            isBuilding = false;
            owner.clearBufferBuilder();
            close();
            return;
        }

        //? if > 1.20.6 {
        MeshData builtBuffer = owner.getBufferBuilder().build();
         //?} else if > 1.18.2 {
        /*BufferBuilder.RenderedBuffer builtBuffer = owner.getBufferBuilder().end();
         *///?}

        this.vertexBuffer.bind();

        if (builtBuffer == null) {
            isBuilding = false;
            return;
        }
        //? if > 1.20.6 && < 1.21.5 {
        /*ByteBufferBuilder byteBufferBuilder = null;
        if (renderMethod.mode() == VertexFormat.Mode.TRIANGLES) {
            int vertexCount = builtBuffer.drawState().vertexCount();
            int bufferSize = vertexCount * Integer.BYTES;
            byteBufferBuilder = new ByteBufferBuilder(bufferSize);
            ((MeshDataExt) builtBuffer).ryansrenderingkit$sortTriangles(
                    byteBufferBuilder,
                    //? if >1.21.1 {
                    RenderSystem.getProjectionType().vertexSorting()
                    //?} else
                    //RenderSystem.getVertexSorting()
            );
        }
        *///?}

        this.vertexBuffer.upload(builtBuffer);

        //? if > 1.20.6 && < 1.21.5 {
        /*if (byteBufferBuilder != null) {
            byteBufferBuilder.close();
        }
        builtBuffer.close();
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

        RenderSystem.getModelViewStack().pushMatrix();

        RenderSystem.getModelViewStack().translate(
                (float) -cameraPos.x,
                (float) -cameraPos.y,
                (float) -cameraPos.z
        );

        //? if < 1.21 {
        /*RenderSystem.applyModelViewMatrix();
        *///?}

        owner.setUpRendererSystem(null);

        RenderSystem.setShader(bufferedRenderMethod.shader());
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        try {
            this.vertexBuffer.drawWithShader(
                    //? if >1.20.6 {
                    RenderSystem.getModelViewStack()
                     //?} else
                    //RenderSystem.getModelViewMatrix()
                    , RenderSystem.getProjectionMatrix(),
                    RenderSystem.getShader()
            );
        }catch (Exception e){
            LOGGER.error("Error while drawing buffered vertex builder:",e);
        }
        VertexBuffer.unbind();
        owner.restoreRendererSystem();

        RenderSystem.getModelViewStack().popMatrix();
        //? if < 1.21 {
        /*RenderSystem.applyModelViewMatrix();
        *///?}
    }
}