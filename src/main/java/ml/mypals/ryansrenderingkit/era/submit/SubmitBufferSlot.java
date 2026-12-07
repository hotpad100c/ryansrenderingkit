package ml.mypals.ryansrenderingkit.era.submit;

import ml.mypals.ryansrenderingkit.compat.BufferSlot;

import com.mojang.blaze3d.vertex.BufferBuilder;
//?if<26.2{
/*import com.mojang.blaze3d.vertex.Tesselator;
*///?}else{
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
//?}
import ml.mypals.ryansrenderingkit.render.RenderMethod;

public final class SubmitBufferSlot implements BufferSlot {
    //? >= 26.2 {
    private ByteBufferBuilder bytes;
    //?}

    @Override
    public BufferBuilder begin(RenderMethod renderMethod) {
        //? if >= 26.2 {
        if (this.bytes != null) {
            this.bytes.close();
        }
        this.bytes = new ByteBufferBuilder(1536);
        return new BufferBuilder(this.bytes, renderMethod.mode(), renderMethod.format());
        //?} else if > 1.20.6 {
        /*return Tesselator.getInstance().begin(renderMethod.mode(), renderMethod.format());
        *///?}
    }

    @Override
    public void close() {
        //? if >= 26.2 {
        if (bytes != null) {
            bytes.close();
            bytes = null;
        }
        //?}
    }
}
