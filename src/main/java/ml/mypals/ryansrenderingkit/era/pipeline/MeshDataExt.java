package ml.mypals.ryansrenderingkit.era.pipeline;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.VertexSorting;

public interface MeshDataExt {
    void ryansrenderingkit$sortTriangles( ByteBufferBuilder byteBufferBuilder,   VertexSorting vertexSorting);

    interface BufferBuilderSortableExt {
        ByteBufferBuilder
        .Result

        ryansrenderingkit$buildSortedIndexBufferTriangles( ByteBufferBuilder byteBufferBuilder,   VertexSorting vertexSorting);
    }
}
