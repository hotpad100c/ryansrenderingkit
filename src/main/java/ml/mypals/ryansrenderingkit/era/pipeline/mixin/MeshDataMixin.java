package ml.mypals.ryansrenderingkit.era.pipeline.mixin;

import com.google.common.primitives.Floats;
import com.mojang.blaze3d.vertex.*;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import com.mojang.renderpearl.api.vertex.VertexFormatElement;
import it.unimi.dsi.fastutil.ints.IntArrays;
import ml.mypals.ryansrenderingkit.era.pipeline.MeshDataExt;
import org.jetbrains.annotations.Nullable;

import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;

import static ml.mypals.ryansrenderingkit.RyansRenderingKit.RENDER_PROFILER;

@Mixin(MeshData.class)
public abstract class MeshDataMixin implements MeshDataExt {

    @Shadow
    @Nullable
    private ByteBufferBuilder.Result indexBuffer;

    @Shadow
    @Final
    private ByteBufferBuilder.Result vertexBuffer;

    @Shadow
    @Final
    private MeshData.DrawState drawState;

    @Unique
    private static

        //? if > 1.20.6 && <1.21.9 {
        /*Vector3f[]
        *///?} else if >= 1.21.9 {
        CompactVectorArray
        //?}
    unpackTriangleCentroids(ByteBuffer byteBuffer, int vertexCount, VertexFormat vertexFormat) {
        int posOffset = vertexFormat.getOffset(VertexFormatElement.POSITION);
        if (posOffset == -1) {
            throw new IllegalArgumentException("Cannot identify triangle centers with no position element");
        }

        FloatBuffer fb = byteBuffer.asFloatBuffer();
        int floatsPerVertex = vertexFormat.getVertexSize() / 4;
        int triangles = vertexCount / 3;
        /*? if < 1.21.9 {*//*Vector3f[]*//*?} else {*/CompactVectorArray/*?}*/centroids = new
        /*? if < 1.21.9 {*//*Vector3f[triangles]*//*?} else {*/CompactVectorArray(triangles)/*?}*/;

        for (int t = 0; t < triangles; t++) {
            int base = t * floatsPerVertex * 3 + posOffset;
            float x0 = fb.get(base);
            float y0 = fb.get(base + 1);
            float z0 = fb.get(base + 2);

            int b1 = base + floatsPerVertex;
            float x1 = fb.get(b1);
            float y1 = fb.get(b1 + 1);
            float z1 = fb.get(b1 + 2);

            int b2 = base + floatsPerVertex * 2;
            float x2 = fb.get(b2);
            float y2 = fb.get(b2 + 1);
            float z2 = fb.get(b2 + 2);
            //? >=1.21.9 {
            centroids.set(t, (x0 + x1 + x2) / 3f, (y0 + y1 + y2) / 3f, (z0 + z1 + z2) / 3f);
            //?} else {
            /*centroids[t] = new Vector3f((x0 + x1 + x2) / 3f, (y0 + y1 + y2) / 3f, (z0 + z1 + z2) / 3f);
            *///?}
        }

        return centroids;
    }

    @Unique
    public void ryansrenderingkit$sortTriangles(
            ByteBufferBuilder byteBufferBuilder,
            VertexSorting vertexSorting) {
        RENDER_PROFILER.push("sortMesh");
        //? if < 1.21.9 {
        /*Vector3f[]
         *///?} else {
        CompactVectorArray
        //?}

                compactVectorArray = unpackTriangleCentroids(this.vertexBuffer.byteBuffer(), this.drawState.vertexCount(), this.drawState.format());

        MeshData.SortState sortState = new MeshData.SortState(compactVectorArray, this.drawState.indexType());
        this.indexBuffer = ((BufferBuilderSortableExt) (Object) sortState).ryansrenderingkit$buildSortedIndexBufferTriangles(byteBufferBuilder, vertexSorting);
        RENDER_PROFILER.pop();
    }
}
