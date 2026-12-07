package ml.mypals.ryansrenderingkit.render.backend;

import ml.mypals.ryansrenderingkit.render.RenderMethod;
import net.minecraft.world.phys.Vec3;

public interface BufferedDrawer {
    void start(RenderMethod renderMethod);

    void end(RenderMethod renderMethod);

    void close();

    void draw(Vec3 cameraPos);

    boolean isBuilding();
}
