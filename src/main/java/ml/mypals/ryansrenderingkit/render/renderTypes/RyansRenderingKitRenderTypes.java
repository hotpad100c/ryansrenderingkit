package ml.mypals.ryansrenderingkit.render.renderTypes;
//? if >= 1.21.5 {
//? if >=26.2 {
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
//?}
//? if >=26.3 {
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
//?}
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
//?if < 26.1{
/*import com.mojang.blaze3d.platform.DepthTestFunction;
*///?}else{
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import java.util.Optional;
//?}
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderPipelines;
//? if >=26.4 {
/*import net.minecraft.client.renderer.BindGroupLayouts;
*///?}
//? if < 1.21.11 {
/*import static net.minecraft.client.renderer.RenderStateShard.ITEM_ENTITY_TARGET;
import static net.minecraft.client.renderer.RenderStateShard.VIEW_OFFSET_Z_LAYERING;
*///?} else {
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderTypes;
//?}
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import ml.mypals.ryansrenderingkit.utils.Compat;

import static ml.mypals.ryansrenderingkit.RyansRenderingKit.MOD_ID;
//?}
public class RyansRenderingKitRenderTypes {

    //? >= 1.21.5 {
    //? if >=26.4 {
    /*private static final RenderPipeline.Snippet DEBUG_FILLED_SNIPPET = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withVertexShader("core/position_color")
            .withFragmentShader("core/position_color")
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
            .buildSnippet();
    private static final RenderPipeline.Snippet LINES_SNIPPET = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withVertexShader("core/rendertype_lines")
            .withFragmentShader("core/rendertype_lines")
            .withDepthStencilState(DepthStencilState.DEFAULT)
            .buildSnippet();

    // 26.4 compiles pipelines on first use; static precompilation closes before this class loads.
    private static RenderPipeline register(RenderPipeline pipeline) {
        return pipeline;
    }
    *///?} else {
    private static final RenderPipeline.Snippet DEBUG_FILLED_SNIPPET = RenderPipelines.DEBUG_FILLED_SNIPPET;
    private static final RenderPipeline.Snippet LINES_SNIPPET = RenderPipelines.LINES_SNIPPET;

    private static RenderPipeline register(RenderPipeline pipeline) {
        return RenderPipelines.register(pipeline);
    }
    //?}

    public static final RenderType/*? if <1.21.11 {*//*.CompositeRenderType*//*?}*/ TRIANGLE;
    public static final RenderPipeline TRIANGLE_PIPELINE;
    /** @deprecated misspelled; use {@link #TRIANGLE_PIPELINE}. */
    @Deprecated
    public static final RenderPipeline TRIANGLE_PIPLINE;
    static{

        TRIANGLE_PIPELINE = register(RenderPipeline.builder(
                                DEBUG_FILLED_SNIPPET)
                        .withLocation(Compat.id(MOD_ID, "pipeline/debug_triangle"))
                        .withCull(false)
                        //? if <26.2 {
                        /*.withVertexFormat(DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.TRIANGLES)
                        *///?} else {
                        .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
                        .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
                        //?}
                        .build());
        TRIANGLE_PIPLINE = TRIANGLE_PIPELINE;
        //? if >=1.21.11 {
        TRIANGLE = RenderType.create("r_triangle",
                RenderSetup./*? if >=26.4 {*//*nonOitBuilder*//*?} else {*/builder/*?}*/(TRIANGLE_PIPELINE).createRenderSetup());
        //?} else {
        /*TRIANGLE = RenderType.create("r_triangle",
                1536,
                false,
                true,
                TRIANGLE_PIPELINE, RenderType.CompositeState.builder().createCompositeState(false));
        *///?}
    }
    //?}

    //? if >= 1.21.5 {
    private static final RenderPipeline noDepthTriangles = register(RenderPipeline.builder(DEBUG_FILLED_SNIPPET)
            .withLocation(Compat.id(MOD_ID, "no_depth_quads"))

            //?if<26.1{
            /*.withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            *///?}else{
            .withDepthStencilState(Optional.of(new DepthStencilState(CompareOp.ALWAYS_PASS, false)))
            //?}
            .withCull(false)
            //? if <26.2 {
            /*.withVertexFormat(DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.TRIANGLES)
            *///?} else {
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
            //?}
            .build());

    //? if >=1.21.11 {

            public static final RenderType SEE_THROUGH_TRIANGLES =
            RenderType.create(
                    "see_through_triangle",
                    RenderSetup./*? if >=26.4 {*//*nonOitBuilder*//*?} else {*/builder/*?}*/(noDepthTriangles)
                            /*? if <26.2 {*//*.sortOnUpload()*//*?}*/.createRenderSetup()
            );
     //?} else {
    /*public static final RenderType.CompositeRenderType SEE_THROUGH_TRIANGLES =
            RenderType.create(
                    "see_through_triangle",
                    256,
                    false,
                    true,
                    noDepthTriangles,
                    RenderType.CompositeState.builder()
                            .createCompositeState(false)
            );
    *///?}


    private static final RenderPipeline noDepthLines = register(RenderPipeline.builder(LINES_SNIPPET)
            .withLocation(Compat.id(MOD_ID, "no_depth_lines"))
            //? < 26.1{
            /*.withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            *///?}else{
            .withDepthStencilState(Optional.of(new DepthStencilState(CompareOp.ALWAYS_PASS, false)))
            //?}
            .withCull(false)
            //? if >=26.3 {
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            //?}
            //? if <1.21.11 {
            /*.withVertexFormat(DefaultVertexFormat.POSITION_COLOR_NORMAL, VertexFormat.Mode.LINES)
            *///?} else if <26.2 {
            /*.withVertexFormat(DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH, VertexFormat.Mode.LINES)
            *///?} else {
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH)
            .withPrimitiveTopology(PrimitiveTopology.LINES)
            //?}
            .build());

    //? if >=1.21.11 {
    public static final RenderType SEE_THROUGH_LINES =
            RenderType.create(
                    "see_through_lines",
                    RenderSetup./*? if >=26.4 {*//*nonOitBuilder*//*?} else {*/builder/*?}*/(noDepthLines).createRenderSetup()
            );
    //?} else {

    /*public static final RenderType.CompositeRenderType SEE_THROUGH_LINES =

    RenderType.create(
            "see_through_lines",
            256,
            false,
            true,
    noDepthLines,
            RenderType.CompositeState.builder()
            .setLayeringState(VIEW_OFFSET_Z_LAYERING)
                            .createCompositeState(false)
    );
    *///?}

    //? if >=1.21.11 {
    private static final RenderPipeline lines = register(RenderPipeline.builder(LINES_SNIPPET)
            .withLocation(Compat.id(MOD_ID, "lines"))
            .withCull(false)
            //? if >=26.3 {
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            //?}
            //? if <26.2 {
            /*.withVertexFormat(DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH, VertexFormat.Mode.LINES)
            *///?} else {
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH)
            .withPrimitiveTopology(PrimitiveTopology.LINES)
            //?}
            .build());

    public static final RenderType LINES =
            RenderType.create("lines",
                    RenderSetup./*? if >=26.4 {*//*nonOitBuilder*//*?} else {*/builder/*?}*/(lines).setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING).createRenderSetup());
    //?} else {
    /*// Vanilla's LINES without its line state, which would replace the width set for the draw with the default one.
    public static final RenderType.CompositeRenderType LINES =
            RenderType.create(
                    "lines",
                    1536,
                    false,
                    false,
                    RenderPipelines.LINES,
                    RenderType.CompositeState.builder()
                            .setLayeringState(VIEW_OFFSET_Z_LAYERING)
                            .setOutputState(ITEM_ENTITY_TARGET)
                            .createCompositeState(false)
            );
    *///?}
    //?}
}
