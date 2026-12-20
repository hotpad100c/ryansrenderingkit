package ml.mypals.ryansrenderingkit;

import ml.mypals.ryansrenderingkit.builderManager.BuilderManagers;
import ml.mypals.ryansrenderingkit.shapeManagers.ShapeManagers;
import ml.mypals.ryansrenderingkit.shapeManagers.ShapeRegistry;
import ml.mypals.ryansrenderingkit.test.DebugCommands;
import ml.mypals.ryansrenderingkit.utils.SimpleRenderProfiler;
import net.fabricmc.api.ClientModInitializer;
//? if >=1.17 {
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
//?} else {
/*import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
*///?}

public class RyansRenderingKit implements ClientModInitializer {
    public static final String MOD_ID = "ryansrenderingkit";
    public static final SimpleRenderProfiler RENDER_PROFILER = new SimpleRenderProfiler();
    public static final Logger LOGGER = /*? if >=1.17 {*/LoggerFactory/*?} else {*//*LogManager*//*?}*/.getLogger(MOD_ID);
    public static boolean endOfWorldTick = false;

    @Override
    public void onInitializeClient() {
        BuilderManagers.init();
        ShapeManagers.init();
        ShapeRegistry.registerDefaults();
        DebugCommands.register();
    }

    public static void onLevelTickEnd(long gameTime) {
        if (gameTime % 20 == 0) {
            RENDER_PROFILER.reset();
        }
        endOfWorldTick = true;
    }

    public static void onLevelTickStart() {
        endOfWorldTick = false;
        RENDER_PROFILER.push("syncTransforms");
        ShapeRegistry.syncTransforms();
        RENDER_PROFILER.pop();
        RENDER_PROFILER.push("tickShapes");
        ShapeRegistry.tickShapes();
        RENDER_PROFILER.pop();
    }

    public static boolean isEndOfWorldTick() {
        return endOfWorldTick;
    }
}