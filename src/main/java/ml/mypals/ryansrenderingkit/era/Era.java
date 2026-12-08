package ml.mypals.ryansrenderingkit.era;

import ml.mypals.ryansrenderingkit.render.backend.Backend;

public final class Era {
    public static final Backend BACKEND =
            //? if >=26.1 {
            new ml.mypals.ryansrenderingkit.era.submit.SubmitBackend();
            //?} else if >=1.21.5 {
            /*new ml.mypals.ryansrenderingkit.era.pipeline.PipelineBackend();
            *///?} else if >=1.20.6 {
            /*new ml.mypals.ryansrenderingkit.era.meshdata.MeshDataBackend();
            *///?} else if >=1.17 {
            /*new ml.mypals.ryansrenderingkit.era.gl.GlBackend();
            *///?} else if >=1.15 {
            /*new ml.mypals.ryansrenderingkit.era.legacy.LegacyBackend();
            *///?} else {
            /*new ml.mypals.ryansrenderingkit.era.glstate.GlStateBackend();
            *///?}

    private Era() {
    }
}
