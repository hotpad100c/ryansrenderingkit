package ml.mypals.ryansrenderingkit.era.legacy;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexFormat;
import it.unimi.dsi.fastutil.ints.IntArrays;

import java.nio.ByteBuffer;

/**
 * Reorders the triangles of the batch still being built so the farthest from the origin come first.
 * 1.16 draws without an index buffer and its BufferBuilder only sorts quads, so the vertex data itself moves.
 */
final class LegacyTriangleSorter {
    private LegacyTriangleSorter() {
    }

    static void sortBackToFront(BufferBuilder builder, VertexFormat format, float originX, float originY, float originZ) {
        int triangles = builder.vertices / 3;
        if (triangles < 2) {
            return;
        }
        ByteBuffer buffer = builder.buffer;
        int base = builder.totalRenderedBytes;
        int vertexBytes = format.getVertexSize();
        int triangleBytes = vertexBytes * 3;

        float[] distances = new float[triangles];
        int[] order = new int[triangles];
        for (int t = 0; t < triangles; t++) {
            int offset = base + t * triangleBytes;
            float cx = 0, cy = 0, cz = 0;
            for (int v = 0; v < 3; v++) {
                int p = offset + v * vertexBytes;
                cx += buffer.getFloat(p);
                cy += buffer.getFloat(p + 4);
                cz += buffer.getFloat(p + 8);
            }
            float dx = cx / 3 - originX, dy = cy / 3 - originY, dz = cz / 3 - originZ;
            distances[t] = dx * dx + dy * dy + dz * dz;
            order[t] = t;
        }
        IntArrays.mergeSort(order, (a, b) -> Float.compare(distances[b], distances[a]));

        byte[] original = new byte[triangles * triangleBytes];
        for (int i = 0; i < original.length; i++) {
            original[i] = buffer.get(base + i);
        }
        int dest = base;
        for (int t : order) {
            int src = t * triangleBytes;
            for (int i = 0; i < triangleBytes; i++) {
                buffer.put(dest++, original[src + i]);
            }
        }
    }
}
