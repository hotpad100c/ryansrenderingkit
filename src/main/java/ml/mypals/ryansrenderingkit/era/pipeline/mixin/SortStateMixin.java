package ml.mypals.ryansrenderingkit.era.pipeline.mixin;

import com.mojang.blaze3d.vertex.*;
import org.spongepowered.asm.mixin.Mixin;
import ml.mypals.ryansrenderingkit.era.pipeline.MeshDataExt;

import org.joml.Vector3f;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.function.IntConsumer;
@Mixin(MeshData.SortState.class)
public abstract class SortStateMixin implements MeshDataExt.BufferBuilderSortableExt {

    @Shadow
    @Final
    private /*? if <1.21.9 {*//*Vector3f[]*//*?} else {*/ CompactVectorArray/*?}*/centroids;

    @Shadow
    @Final
    private VertexFormat.IndexType indexType;

    @Shadow
    protected abstract it.unimi.dsi.fastutil.ints.IntConsumer indexWriter(long par1, VertexFormat.IndexType par2);

    @Unique
    public ByteBufferBuilder.Result
    ryansrenderingkit$buildSortedIndexBufferTriangles(
            ByteBufferBuilder byteBufferBuilder,
            VertexSorting vertexSorting) {
        int[] sortedTriangleIndices = vertexSorting.sort(this.centroids);

        long offset = byteBufferBuilder.reserve(sortedTriangleIndices.length * 3 * this.indexType.bytes);
        IntConsumer intConsumer = this.indexWriter(offset, this.indexType);
        for (int i : sortedTriangleIndices) {
            int baseVertex = i * 3;
            intConsumer.accept(baseVertex);
            intConsumer.accept(baseVertex + 1);
            intConsumer.accept(baseVertex + 2);
        }
        return byteBufferBuilder.build();
    }
    
}