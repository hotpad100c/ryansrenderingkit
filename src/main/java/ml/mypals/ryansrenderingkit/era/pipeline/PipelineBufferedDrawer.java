package ml.mypals.ryansrenderingkit.era.pipeline;

import ml.mypals.ryansrenderingkit.builders.vertexBuilders.BufferedVertexBuilder;
import ml.mypals.ryansrenderingkit.render.backend.BufferedDrawer;
import com.mojang.blaze3d.systems.RenderSystem;

import com.mojang.blaze3d.systems.*;
import com.mojang.blaze3d.vertex.*;

//? if >1.21.1 && <1.21.6 {
/*import com.mojang.blaze3d.buffers.BufferType;
import com.mojang.blaze3d.buffers.BufferUsage;
*///?}

import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderTarget;

//? if >1.21.5 {
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.textures.GpuTextureView;
//? if >=26.2 {
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.commands.RenderPass;
//?}
//? if <1.19.4 {
/*import com.mojang.math.Vector3f;
*///?} else {
import org.joml.Vector3f;
//?}
import org.joml.Vector4f;
//?}
import ml.mypals.ryansrenderingkit.render.RenderMethod;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.function.Consumer;

import static ml.mypals.ryansrenderingkit.RyansRenderingKit.LOGGER;

public final class PipelineBufferedDrawer implements BufferedDrawer {
    private final BufferedVertexBuilder owner;
    private GpuBuffer vertexBuffer;
    private int indexCount = 0;
    private GpuBuffer indexBuffer;
    /** False when {@link #indexBuffer} is RenderSystem's shared sequential buffer, which we must not close. */
    private boolean ownsIndexBuffer = false;
    private boolean isBuilding = false;

    private RenderMethod bufferedRenderMethod;

    public PipelineBufferedDrawer(BufferedVertexBuilder owner, RenderMethod renderMethod) {
        this.owner = owner;
        this.bufferedRenderMethod = renderMethod;
    }

    @Override
    public boolean isBuilding() {
        return isBuilding;
    }

    @Override
    public void start(RenderMethod renderMethod) {
        if (this.vertexBuffer != null || indexBuffer != null ) {
            close();
        }

        owner.beginBuffer(renderMethod);
        this.bufferedRenderMethod = renderMethod;
        isBuilding = true;
    }

    @Override
    public void end(RenderMethod renderMethod) {

        if (!isBuilding || owner.getBufferBuilder().vertices == 0) {
            isBuilding = false;
            owner.clearBufferBuilder();
            close();
            return;
        }

        MeshData builtBuffer = owner.getBufferBuilder().build();

        GpuDevice gpuDevice = RenderSystem.getDevice();
        if(this.vertexBuffer == null || this.vertexBuffer.isClosed()) {
            //? if < 1.21.6 {
            /*CommandEncoder commandEncoder = gpuDevice.createCommandEncoder();
            this.vertexBuffer = gpuDevice.createBuffer(() -> "Vertex buffer for " + String.valueOf(this),
                    BufferType.VERTICES, BufferUsage.DYNAMIC_WRITE, builtBuffer.vertexBuffer());
            commandEncoder.writeToBuffer(vertexBuffer, builtBuffer.vertexBuffer(), 0);
            *///?} else {
            this.vertexBuffer = gpuDevice.createBuffer(() -> "Vertex buffer for " + String.valueOf(this),
                    GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_COPY_DST, builtBuffer.vertexBuffer());

            //?}
        }

        indexCount = builtBuffer.drawState().indexCount();

        if(builtBuffer.indexBuffer() == null) {
            // RenderSystem's shared sequential index buffer. Re-fetched on every rebuild because it is
            // recreated whenever it has to grow -- a cached handle would name a deleted buffer. Never
            // ours to close; see releaseIndexBuffer().
            releaseIndexBuffer();
            RenderSystem.AutoStorageIndexBuffer autoStorageIndexBuffer =
                    RenderSystem.getSequentialBuffer(bufferedRenderMethod.mode());
            this.indexBuffer = autoStorageIndexBuffer.getBuffer(indexCount);
            this.ownsIndexBuffer = false;
        } else if(this.indexBuffer == null || this.indexBuffer.isClosed()) {
            //? <1.21.6 {
            /*CommandEncoder commandEncoder = gpuDevice.createCommandEncoder();
            this.indexBuffer = gpuDevice.createBuffer(() -> "Index buffer for " + String.valueOf(this),
                    BufferType.INDICES, BufferUsage.DYNAMIC_WRITE, builtBuffer.indexBuffer());
            commandEncoder.writeToBuffer(indexBuffer, builtBuffer.indexBuffer(), 0);
            *///?} else {
            this.indexBuffer = gpuDevice.createBuffer(() -> "Index buffer for " + String.valueOf(this),
                    GpuBuffer.USAGE_INDEX | GpuBuffer.USAGE_COPY_DST, builtBuffer.indexBuffer());
            //?}
            this.ownsIndexBuffer = true;
        }

        if (builtBuffer == null) {
            isBuilding = false;
            return;
        }

        builtBuffer.close();

        isBuilding = false;
        owner.clearBufferBuilder();
    }

    @Override
    public void close() {

            if (vertexBuffer != null) {
                vertexBuffer.close();
                vertexBuffer = null;
            }
            releaseIndexBuffer();

        isBuilding = false;
    }

    /** Drops the index buffer, destroying it only when we allocated it rather than borrowed it. */
    private void releaseIndexBuffer() {
        if (indexBuffer != null) {
            if (ownsIndexBuffer) {
                indexBuffer.close();
            }
            indexBuffer = null;
            ownsIndexBuffer = false;
        }
    }

    @Override
    public void draw(Vec3 cameraPos) {
        if (vertexBuffer == null || indexBuffer == null  || bufferedRenderMethod == null) {
            return;
        }

        RenderSystem.getModelViewStack().pushMatrix();

        RenderSystem.getModelViewStack().translate(
                (float) -cameraPos.x,
                (float) -cameraPos.y,
                (float) -cameraPos.z
        );

        owner.setUpRendererSystem(null);

        //? if <= 1.21.5 {

        /*RenderTarget renderTarget = bufferedRenderMethod.normalRenderType().getRenderTarget();
        try (RenderPass renderPass =
                     RenderSystem.getDevice().createCommandEncoder()
                             .createRenderPass(renderTarget.getColorTexture(),
                                     OptionalInt.empty(),
                                     renderTarget.useDepth ? renderTarget.getDepthTexture()
                                             : null, OptionalDouble.empty())) {
            if(owner.isSeeThrough()){
                renderPass.setPipeline(bufferedRenderMethod.seeThroughType().getRenderPipeline());
            }else{
                renderPass.setPipeline(bufferedRenderMethod.normalRenderType().getRenderPipeline());
            }
            renderPass.setVertexBuffer(0, vertexBuffer);
            if (RenderSystem.SCISSOR_STATE.isEnabled()) {
                renderPass.enableScissor(RenderSystem.SCISSOR_STATE);
            }

            RenderSystem.AutoStorageIndexBuffer autoStorageIndexBuffer
                    = RenderSystem.getSequentialBuffer(bufferedRenderMethod.mode());

            renderPass.setIndexBuffer(indexBuffer, autoStorageIndexBuffer.type());
            renderPass.drawIndexed(0, indexCount);
        }

        *///?} else {
        GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().writeTransform(
                //?if<26.2{
                /*RenderSystem.getModelViewMatrix()
                *///?}else{
                RenderSystem.getModelViewMatrixCopy()
                //?}
                , new Vector4f(1.0F, 1.0F, 1.0F, 1.0F),
                new Vector3f(),
                /*? if <1.21.11 {*//*RenderSystem.getTextureMatrix(), RenderSystem.getShaderLineWidth()*//*?}else if < 26.2{*//*bufferedRenderMethod.normalRenderType().state.textureTransform.getMatrix()*//*?}else{*/bufferedRenderMethod.normalRenderType().state.textureTransform.createMatrix() /*?}*/);
        //? if >=26.3 {
        RenderTarget renderTarget = Minecraft.getInstance().gameRenderer.mainRenderTarget();
        GpuTextureView gpuTextureView = renderTarget.getColorTextureView();
        GpuTextureView gpuTextureView2 = renderTarget.hasDepth() ? renderTarget.getDepthTextureView() : null;
        //?} else if >=1.21.11 {
        /*RenderTarget renderTarget = bufferedRenderMethod.normalRenderType().state.outputTarget.getRenderTarget();
        GpuTextureView gpuTextureView = RenderSystem.outputColorTextureOverride != null ? RenderSystem.outputColorTextureOverride : renderTarget.getColorTextureView();
        GpuTextureView gpuTextureView2 = renderTarget.useDepth ? (RenderSystem.outputDepthTextureOverride != null ? RenderSystem.outputDepthTextureOverride : renderTarget.getDepthTextureView()) : null;
        *///?} else {
        /*RenderTarget renderTarget = bufferedRenderMethod.normalRenderType().state.outputState.getRenderTarget();
        GpuTextureView gpuTextureView = RenderSystem.outputColorTextureOverride != null ? RenderSystem.outputColorTextureOverride : renderTarget.getColorTextureView();
        GpuTextureView gpuTextureView2 = renderTarget.useDepth ? (RenderSystem.outputDepthTextureOverride != null ? RenderSystem.outputDepthTextureOverride : renderTarget.getDepthTextureView()) : null;
        *///?}

        try (RenderPass renderPass =
            RenderSystem.getDevice().createCommandEncoder()
                 .createRenderPass(()->"RenderPass_"
                 +bufferedRenderMethod.normalRenderType().toString()
                 +this.getClass(),
                 gpuTextureView,
                 /*? if <26.2 {*//*OptionalInt.empty()*//*?} else {*/Optional.empty()/*?}*/,
                 gpuTextureView2,
                 OptionalDouble.empty()
                 )
        ){
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
            if(owner.isSeeThrough()){
                //? if >=26.3 {
                renderPass.setPipeline(RenderSystem.getCompiledPipeline(bufferedRenderMethod.seeThroughType().pipeline()));
                //?} else if >=1.21.11 {
                /*renderPass.setPipeline(bufferedRenderMethod.seeThroughType().pipeline());
                *///?} else {
                /*renderPass.setPipeline(bufferedRenderMethod.seeThroughType().renderPipeline);
                *///?}
            }else{
                //? if >=26.3 {
                renderPass.setPipeline(RenderSystem.getCompiledPipeline(bufferedRenderMethod.normalRenderType().pipeline()));
                //?} else if >=1.21.11 {
                /*renderPass.setPipeline(bufferedRenderMethod.normalRenderType().pipeline());
                *///?} else {
                /*renderPass.setPipeline(bufferedRenderMethod.normalRenderType().renderPipeline);
                *///?}
            }
            renderPass.setVertexBuffer(0, vertexBuffer/*? if >=26.2 {*/.slice()/*?}*/);
            ScissorState scissorState = RenderSystem.getScissorStateForRenderTypeDraws();
            if (scissorState.enabled()) {
                renderPass.enableScissor(scissorState.x(), scissorState.y(), scissorState.width(), scissorState.height());
            }

            RenderSystem.AutoStorageIndexBuffer autoStorageIndexBuffer
                    = RenderSystem.getSequentialBuffer(bufferedRenderMethod.mode());

            renderPass.setIndexBuffer(indexBuffer, autoStorageIndexBuffer.type());
            renderPass.drawIndexed(/*? if <26.2 {*//*0, 0, indexCount, 1*//*?} else {*/indexCount, 1, 0, 0, 0/*?}*/);

        }
        //?}
        owner.restoreRendererSystem();

        RenderSystem.getModelViewStack().popMatrix();
    }
}