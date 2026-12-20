package ml.mypals.ryansrenderingkit.test;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import ml.mypals.ryansrenderingkit.era.Era;
//? if >=1.16 {
import net.fabricmc.loader.api.FabricLoader;
//?} else if >=1.15 {
/*import ml.mypals.ryansrenderingkit.era.legacy.command.LegacyCommandSource;
import ml.mypals.ryansrenderingkit.era.legacy.command.LegacyCommands;
*///?} else {
/*import ml.mypals.ryansrenderingkit.era.glstate.command.LegacyCommandSource;
import ml.mypals.ryansrenderingkit.era.glstate.command.LegacyCommands;
*///?}
import net.minecraft.network.chat.Component;

import java.util.function.BiConsumer;

import static ml.mypals.ryansrenderingkit.RyansRenderingKit.RENDER_PROFILER;

public final class DebugCommands {
    private DebugCommands() {
    }

    public static void register() {
        //? if >=1.16 {
        if (FabricLoader.getInstance().isModLoaded(/*? if >1.18.2 {*/"fabric-command-api-v2"/*?} else {*//*"fabric-command-api-v1"*//*?}*/)) {
            FabricDebugCommands.register();
        }
        //?} else
        //LegacyCommands.DISPATCHER.register(DebugCommands.<LegacyCommandSource>build(LegacyCommandSource::sendFeedback));
    }

    static <S> LiteralArgumentBuilder<S> build(BiConsumer<S, Component> feedback) {
        return DebugCommands.<S>literal("ryansRenderingKit_DEBUG")
                .then(DebugCommands.<S>literal("toggle").executes(ctx -> {
                    boolean enabled = Debug.toggleDebugMode();
                    feedback.accept(ctx.getSource(), Era.BACKEND.textRenderer().literal(
                            "Ryan's Rendering Kit Debug Mode: " + (enabled ? "§aENABLED" : "§cDISABLED")));
                    return 1;
                }))
                .then(DebugCommands.<S>literal("profile").executes(ctx -> {
                    RENDER_PROFILER.print();
                    RENDER_PROFILER.reset();
                    feedback.accept(ctx.getSource(), Era.BACKEND.textRenderer().literal(
                            "Ryan's Rendering Kit Profile printed to the console."));
                    return 0;
                }))
                .then(DebugCommands.<S>literal("reload").executes(ctx -> {
                    Debug.added = false;
                    feedback.accept(ctx.getSource(), Era.BACKEND.textRenderer().literal(
                            "Ryan's Rendering Kit Debug Shapes Reloaded."));
                    return 0;
                }));
    }

    private static <S> LiteralArgumentBuilder<S> literal(String name) {
        return LiteralArgumentBuilder.literal(name);
    }
}
