package ml.mypals.ryansrenderingkit.era.glstate;

import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import org.lwjgl.opengl.GL11;

// 1.14's VertexFormat cannot set up its own vertex arrays; this does it for the position/color/normal formats used here.
final class GlStateClientState {
    private GlStateClientState() {
    }

    static void setup(VertexFormat format) {
        int stride = format.getVertexSize();
        for (int i = 0; i < format.getElementCount(); i++) {
            VertexFormatElement element = format.getElement(i);
            long offset = format.getOffset(i);
            switch (element.getUsage()) {
                case POSITION -> {
                    GL11.glVertexPointer(element.getCount(), GL11.GL_FLOAT, stride, offset);
                    GL11.glEnableClientState(GL11.GL_VERTEX_ARRAY);
                }
                case COLOR -> {
                    GL11.glColorPointer(element.getCount(), GL11.GL_UNSIGNED_BYTE, stride, offset);
                    GL11.glEnableClientState(GL11.GL_COLOR_ARRAY);
                }
                case NORMAL -> {
                    GL11.glNormalPointer(GL11.GL_BYTE, stride, offset);
                    GL11.glEnableClientState(GL11.GL_NORMAL_ARRAY);
                }
                default -> {
                }
            }
        }
    }

    static void clear() {
        GL11.glDisableClientState(GL11.GL_VERTEX_ARRAY);
        GL11.glDisableClientState(GL11.GL_COLOR_ARRAY);
        GL11.glDisableClientState(GL11.GL_NORMAL_ARRAY);
    }
}
