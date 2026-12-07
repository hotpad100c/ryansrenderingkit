package ml.mypals.ryansrenderingkit.era.gl;

//? if > 1.19.4
import com.mojang.blaze3d.vertex.VertexSorting;

public interface MeshDataExt {
    void ryansrenderingkit$sortTriangles( /*? if >1.19.4 {*/VertexSorting vertexSorting/*?}*/);

    interface BufferBuilderSortableExt {
        void
        ryansrenderingkit$buildSortedIndexBufferTriangles( /*? if >1.19.4 {*/VertexSorting vertexSorting/*?}*/);
    }
}
