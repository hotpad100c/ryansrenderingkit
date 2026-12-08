package ml.mypals.ryansrenderingkit.render;

//? if >=26.2 {
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
//?}
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.vertex.VertexFormat;
//? if >=1.21.5 {
import ml.mypals.ryansrenderingkit.render.renderTypes.RyansRenderingKitRenderTypes;
import net.minecraft.client.renderer.rendertype.RenderType;
import static ml.mypals.ryansrenderingkit.render.renderTypes.RyansRenderingKitRenderTypes.*;

//?} else if <=1.21.1 && >=1.17 {
/*import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import java.util.function.Supplier;
*///?} else if >1.21.1 {
/*import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.client.renderer.ShaderProgram;
*///?}
//? if >=1.21.11 {
import net.minecraft.client.renderer.rendertype.RenderTypes;
//?}
//? if <1.17 {
/*import org.lwjgl.opengl.GL11;
*///?}
import org.jetbrains.annotations.NotNull;


public final class RenderMethod {
    //? if >= 1.21.6 {
    private final RenderType/*? if <1.21.11 {*//*.CompositeRenderType*//*?}*/ seeThroughType;
    private final RenderType/*? if <1.21.11 {*//*.CompositeRenderType*//*?}*/ normalRenderType;
    //?} else if >= 1.21.5 {
    /*private final RenderType seeThroughType;
    private final RenderType normalRenderType;
    *///?} else if >1.21.1 {
    /*private final ShaderProgram shader;
    *///?} else if >=1.17 {
    /*private final Supplier<ShaderInstance> shader;
    *///?}
    private final /*? if >=26.2 {*/PrimitiveTopology/*?} else if >=1.17 {*//*VertexFormat.Mode*//*?} else {*//*int*//*?}*/ mode;
    private final VertexFormat format;
    private final boolean cullFace;

    public RenderMethod(
            //? if >= 1.21.6 {
            RenderType/*? if <1.21.11 {*//*.CompositeRenderType*//*?}*/ seeThroughType,
            RenderType/*? if <1.21.11 {*//*.CompositeRenderType*//*?}*/ normalRenderType,
            //?} else if >= 1.21.5 {
            /*@NotNull RenderType seeThroughType,
            @NotNull RenderType normalRenderType,
            *///?} else if >1.21.1 {
            /*@NotNull ShaderProgram shader,
            *///?} else if >=1.17 {
            /*@NotNull Supplier<ShaderInstance> shader,
            *///?}
            @NotNull /*? if >=26.2 {*/PrimitiveTopology/*?} else if >=1.17 {*//*VertexFormat.Mode*//*?} else {*//*int*//*?}*/ mode,
            @NotNull VertexFormat format,
            boolean cullFace
    ) {
        //? if >= 1.21.5 {
        this.seeThroughType = seeThroughType;
        this.normalRenderType = normalRenderType;
        //?} else if >=1.17 {
        /*this.shader = shader;
        *///?}
        this.mode = mode;
        this.format = format;
        this.cullFace = cullFace;
    }

    //? if >= 1.21.6 {
    public RenderType/*? if <1.21.11 {*//*.CompositeRenderType*//*?}*/ seeThroughType() {
        return seeThroughType;
    }

    public RenderType/*? if <1.21.11 {*//*.CompositeRenderType*//*?}*/ normalRenderType() {
        return normalRenderType;
    }
    //?} else if >= 1.21.5 {
    /*public RenderType seeThroughType() {
        return seeThroughType;
    }

    public RenderType normalRenderType() {
        return normalRenderType;
    }
    *///?} else if >1.21.1 {
    /*public ShaderProgram shader() {
        return shader;
    }
    *///?} else if >=1.17 {
    /*public Supplier<ShaderInstance> shader() {
        return shader;
    }
    *///?}

    public /*? if >=26.2 {*/PrimitiveTopology/*?} else if >=1.17 {*//*VertexFormat.Mode*//*?} else {*//*int*//*?}*/ mode() {
        return mode;
    }

    public VertexFormat format() {
        return format;
    }

    public boolean cullFace() {
        return cullFace;
    }

    private Object[] components() {
        return new Object[]{
                //? if >= 1.21.5 {
                seeThroughType, normalRenderType,
                //?} else if >=1.17 {
                /*shader,
                *///?}
                mode, format, cullFace
        };
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof RenderMethod other && java.util.Arrays.equals(components(), other.components());
    }

    @Override
    public int hashCode() {
        return java.util.Arrays.hashCode(components());
    }

    @Override
    public String toString() {
        return "RenderMethod" + java.util.Arrays.toString(components());
    }

    public static final RenderMethod LINES = new RenderMethod(
            //? if >= 1.21.5 {
            SEE_THROUGH_LINES,
            /*? if <1.21.11 {*//*RenderType.*//*?} else {*/RyansRenderingKitRenderTypes. /*?}*/LINES,
            //?} else if >1.21.1 {
            /*CoreShaders.RENDERTYPE_LINES,
            *///?} else if >=1.17 {
            /*GameRenderer::getRendertypeLinesShader,
            *///?}
            //? if >=26.2 {
            PrimitiveTopology.LINES,
            //?} else if >=1.17 {
            /*VertexFormat.Mode.LINES,
            *///?} else {
            /*GL11.GL_LINES,
            *///?}
            //? if >=1.21.11 {
            DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH,
            //?} else if >=1.17 {
            /*DefaultVertexFormat.POSITION_COLOR_NORMAL,
            *///?} else {
            /*DefaultVertexFormat.POSITION_COLOR,
            *///?}
            false
    );

    public static final RenderMethod TRIANGLES = new RenderMethod(
            //? if >= 1.21.5 {
            SEE_THROUGH_TRIANGLES,
            TRIANGLE,
            //?} else if >1.21.1 {
            /*CoreShaders.POSITION_COLOR,
            *///?} else if >=1.17 {
            /*GameRenderer::getPositionColorShader,
            *///?}
            //? if >=26.2 {
            PrimitiveTopology.TRIANGLES,
            //?} else if >=1.17 {
            /*VertexFormat.Mode.TRIANGLES,
            *///?} else {
            /*GL11.GL_TRIANGLES,
            *///?}
            DefaultVertexFormat.POSITION_COLOR,
            true
    );
}
