package ml.mypals.ryansrenderingkit.era.submit;
//? if >=26.2 {

import net.minecraft.client.renderer.SubmitNodeCollector;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** The engine's submit collector for the frame being collected, and draws held until the main pass ends. */
public final class SubmitFrame {
    private static SubmitNodeCollector collector;
    private static final List<Runnable> pending = new ArrayList<>();

    private SubmitFrame() {
    }

    @Nullable
    public static SubmitNodeCollector collector() {
        return collector;
    }

    public static void collect(SubmitNodeCollector frameCollector, Runnable render) {
        collector = frameCollector;
        try {
            render.run();
        } finally {
            collector = null;
        }
    }

    static boolean defer(Runnable draw) {
        if (collector == null) {
            return false;
        }
        pending.add(draw);
        return true;
    }

    public static void drawPending() {
        List<Runnable> draws = new ArrayList<>(pending);
        pending.clear();
        for (Runnable draw : draws) {
            draw.run();
        }
    }
}
//?}
