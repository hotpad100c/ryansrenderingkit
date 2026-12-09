package ml.mypals.ryansrenderingkit;

import ml.mypals.ryansrenderingkit.builderManager.BuilderManagers;
import ml.mypals.ryansrenderingkit.era.Era;
import ml.mypals.ryansrenderingkit.shapeManagers.ShapeManagers;
import ml.mypals.ryansrenderingkit.shapeManagers.ShapeRegistry;
import ml.mypals.ryansrenderingkit.test.Debug;
import ml.mypals.ryansrenderingkit.utils.SimpleRenderProfiler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;
//? if >= 26.1 {
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
//?} else if >=1.21.10 {
/*import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
*///?} else if =1.21.9 {
/*import ml.mypals.ryansrenderingkit.render.nine.WorldRenderContext;
 *///?} else if >=1.16 {
/*import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
*///?}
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
        Era.BACKEND.registerHooks();
        Debug.init();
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

    /** @deprecated Rendering is hooked up by the era backend; kept for callers of the old entry point. */
    @Deprecated
    public /*? if = 1.21.9 {*//*static*//*?}*/ void handleRenderLast(/*? if >= 26.1 {*/LevelRenderContext/*?} else if >=1.16 {*//*WorldRenderContext*//*?} else {*//*Object*//*?}*/ ctx) {
        Era.BACKEND.renderFromEvent(ctx);
    }
}