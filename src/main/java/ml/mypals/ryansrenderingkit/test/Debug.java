package ml.mypals.ryansrenderingkit.test;

import ml.mypals.ryansrenderingkit.shapeManagers.ShapeRegistry;
import ml.mypals.ryansrenderingkit.utils.Compat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import ml.mypals.ryansrenderingkit.era.Era;
import ml.mypals.ryansrenderingkit.builders.shapeBuilders.ShapeGenerator;
import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.basics.BoxLikeShape;
import ml.mypals.ryansrenderingkit.shape.basics.CircleLikeShape;
import ml.mypals.ryansrenderingkit.shape.basics.core.TwoPointsLineShape;
import ml.mypals.ryansrenderingkit.shape.box.BoxShape;
import ml.mypals.ryansrenderingkit.shape.line.LineShape;
import ml.mypals.ryansrenderingkit.shape.line.StripLineShape;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.BlockShape;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.EntityShape;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.ItemShape;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.TextShape;
import ml.mypals.ryansrenderingkit.transform.shapeTransformers.DefaultTransformer;
//? if >1.18.2 {
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.world.item.ItemDisplayContext;
//?} else if >=1.16 {
/*import net.fabricmc.fabric.api.client.command.v1.FabricClientCommandSource;
*///?} else if >=1.15 {
/*import ml.mypals.ryansrenderingkit.era.legacy.command.LegacyCommandSource;
*///?} else {
/*import ml.mypals.ryansrenderingkit.era.glstate.command.LegacyCommandSource;
*///?}
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
//?if<=1.18.2{
/*import net.minecraft.client.renderer.block.model.ItemTransforms;
*///?}
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

import static ml.mypals.ryansrenderingkit.RyansRenderingKit.MOD_ID;
import static ml.mypals.ryansrenderingkit.RyansRenderingKit.RENDER_PROFILER;

public class Debug {
    public static boolean added = true;
    public static Random random = new Random();
    public static float spacing = 8.0f;
    public static int index = 0;
    public static boolean ENABLE_DEBUG = false;
    private static final double SCENE_DISTANCE = 8.0;
    private static Vec3 sceneOrigin = Vec3.ZERO;
    private static Direction sceneForward = Direction.SOUTH;

    static Color randomColor() {
        return new Color(
                random.nextInt(256),
                random.nextInt(256),
                random.nextInt(256),
                100+random.nextInt(156)
        );
    }

    static float xPos() {
        return (index++ * spacing);
    }

    private static void placeSceneInFrontOf(Player player) {
        sceneForward = player.getDirection();
        sceneOrigin = player.position().add(
                sceneForward.getStepX() * SCENE_DISTANCE, 0, sceneForward.getStepZ() * SCENE_DISTANCE);
    }

    static Vec3 at(double right, double up, double forward) {
        Direction r = sceneForward.getClockWise();
        return sceneOrigin.add(
                r.getStepX() * right + sceneForward.getStepX() * forward,
                up,
                r.getStepZ() * right + sceneForward.getStepZ() * forward);
    }

    static Vec3 minCorner(Vec3 a, Vec3 b) {
        return new Vec3(Math.min(a.x, b.x), Math.min(a.y, b.y), Math.min(a.z, b.z));
    }

    static Vec3 maxCorner(Vec3 a, Vec3 b) {
        return new Vec3(Math.max(a.x, b.x), Math.max(a.y, b.y), Math.max(a.z, b.z));
    }

    private static LiteralArgumentBuilder</*? if >=1.16 {*/FabricClientCommandSource/*?} else {*//*LegacyCommandSource*//*?}*/> literal(String name) {
        return LiteralArgumentBuilder.literal(name);
    }

    public static void registerDebugCommands(CommandDispatcher</*? if >=1.16 {*/FabricClientCommandSource/*?} else {*//*LegacyCommandSource*//*?}*/> dispatcher) {

        var root = literal("ryansRenderingKit_DEBUG")
                .then(literal("toggle")
                        .executes(ctx -> {
                            boolean newValue = toggleDebugMode();
                            ctx.getSource().sendFeedback(
                                    Era.BACKEND.textRenderer().literal("Ryan's Rendering Kit Debug Mode: " + (newValue ?
                                            "§aENABLED"
                                            : "§cDISABLED")));
                            return 1;
                        })
                ).then(literal("profile")
                        .executes(ctx -> {
                            RENDER_PROFILER.print();
                            RENDER_PROFILER.reset();
                            ctx.getSource().sendFeedback(
                                    Era.BACKEND.textRenderer().literal("Ryan's Rendering Kit Profile printed to the console."));
                            return 0;
                        })
                );
        root.then(literal("reload")
                .executes(ctx -> {
                    added = false;
                    ctx.getSource().sendFeedback(
                            Era.BACKEND.textRenderer().literal("Ryan's Rendering Kit Debug Shapes Reloaded."));
                    return 0;
                })
        );
        dispatcher.register(root);
    }

    private static boolean toggleDebugMode() {
        ENABLE_DEBUG = !ENABLE_DEBUG;
        if (!ENABLE_DEBUG) {
            added = true;
            ShapeRegistry.removeAll(
                    Compat.id(MOD_ID, "test")
            );
        } else {
            added = false;
        }
        return ENABLE_DEBUG;
    }

    public static void init() {
        //? if >= 26.1 {
        ClientTickEvents.START_LEVEL_TICK.register(client -> {
         //?} else {
        /*ClientTickEvents.START_WORLD_TICK.register(client -> {
            *///?}
            if (added || !ENABLE_DEBUG) return;
            Player scenePlayer = Minecraft.getInstance().player;
            if (scenePlayer == null) return;
            placeSceneInFrontOf(scenePlayer);
            index = 0;
            ShapeRegistry.removeAll(
                    Compat.id(MOD_ID, "test")
            );

            ShapeRegistry.add(
                    Compat.id(MOD_ID, "test/demo_face_circle"),
                    ShapeGenerator.generateFaceCircle()
                            .pos(new Vec3(29999984, 0, 0))
                            .radius(2.0f)
                            .segments(64)
                            .axis(CircleLikeShape.CircleAxis.Y)
                            .color(randomColor())
                            .seeThrough(false)
                            .transform((t) -> {
                                float time = client.getGameTime();
                                t.setShapeWorldRotationDegrees(0, time * 3, 0);
                            })
                            .build(RenderHint.DYNAMIC)
            );
            float circleX = xPos();
            ShapeRegistry.add(
                    Compat.id(MOD_ID, "test/demo_line_circle"),
                    ShapeGenerator.generateLineCircle()
                            .pos(at(circleX, 0, 0))
                            .radius(2.0f)
                            .segments(64)
                            .axis(CircleLikeShape.CircleAxis.Y)
                            .lineWidth(3.0f)
                            .color(randomColor())
                            .seeThrough(false)
                            .transform((t) -> {
                                float time = client.getGameTime();

                                double offset = (Math.sin(time * 0.05));
                                t.setShapeLocalRotationDegrees(0, time * 4, 0);
                                t.setShapeWorldRotationDegrees(time * 4, 0, 0);
                                t.setShapeWorldPivot(at(circleX, 0, offset * 1));
                            })
                            .build(RenderHint.STATIC)
            );

            ShapeRegistry.add(
                    Compat.id(MOD_ID, "test/demo_sphere"),
                    ShapeGenerator.generateSphere()
                            .pos(at(xPos(), 0, 0))
                            .radius(2.0f)
                            .segments(32)
                            .color(randomColor())
                            .seeThrough(true)
                            .transform((t) -> {
                                float time = client.getGameTime();
                                t.setShapeWorldRotationDegrees(time * 2, time * 3, 0);
                            })
                            .build(RenderHint.STATIC)
            );

            Vec3 spos = at(xPos(), 0, 20);
            Shape s1 = ShapeGenerator.generateSphere()
                    .pos(spos)
                    .radius(2.0f)
                    .segments(6)
                    .color(randomColor())
                    .seeThrough(false)
                    .transform((t) -> {
                        float time = client.getGameTime();
                        t.setShapeWorldRotationDegrees(0, time * 3, 0);

                        float yOffset = (float) Math.sin(time * 0.1) * 2f;
                        Vec3 worldPivot = t.getShapeWorldPivot(false);
                        t.setShapeWorldPivot(new Vec3(worldPivot.x, spos.y + yOffset, worldPivot.z));
                    })
                    .build(RenderHint.DYNAMIC);

            Shape s2 = ShapeGenerator.generateSphere()
                    .pos(new Vec3(15, 0, 0))
                    .radius(1.0f)
                    .segments(3)
                    .color(randomColor())
                    .seeThrough(false)
                    .transform((t) -> {
                        float time = client.getGameTime();
                        t.setShapeWorldRotationDegrees(0, time * 6, 0);
                    })
                    .build(RenderHint.DYNAMIC);

            Shape s3 = ShapeGenerator.generateSphere()
                    .pos(new Vec3(7, 0, 0))
                    .radius(0.3f)
                    .segments(5)
                    .color(randomColor())
                    .seeThrough(true)
                    .transform((t) -> {
                        float time = client.getGameTime();
                        if (t.getShape().isPlayerLookingAt().hit) {
                            t.getShape().setBaseColor(new Color(255, 234, 0, 100));
                        } else {
                            t.getShape().setBaseColor(new Color(255, 0, 251, 100));
                        }
                    })
                    .build(RenderHint.DYNAMIC);

            s2.addChild(s3);
            s1.addChild(s2);

            ShapeRegistry.add(
                    Compat.id(MOD_ID, "test/demo_sphere_2"),
                    s1
            );
            ShapeRegistry.add(
                    Compat.id(MOD_ID, "test/demo_sphere_2_child"),
                    s2
            );
            ShapeRegistry.add(
                    Compat.id(MOD_ID, "test/demo_sphere_3_child"),
                    s3
            );

            ShapeRegistry.add(
                    Compat.id(MOD_ID, "test/demo_obj_model"),
                    ShapeGenerator.generateObjModel()
                            .pos(at(xPos(), 0, 0))
                            .model(Compat.id(MOD_ID, "models/monkey.obj"))
                            .color(randomColor())
                            .seeThrough(false)
                            .transform((transformer) -> {
                                float time = client.getGameTime();
                                transformer.setShapeWorldRotationDegrees(0, time * 5, 0);
                                Shape shape = transformer.getShape();
                                if (shape.isPlayerLookingAt().hit) {
                                    if (Minecraft.getInstance()./*? if >=26.4 {*//*options.keyAttack.isDown()*//*?} else {*/mouseHandler.isLeftPressed()/*?}*/) {
                                        Player player = Minecraft.getInstance().player;
                                        if (!shape.getCustomData("isHolding", false)) {
                                            shape.putCustomData("isHolding", true);
                                            double distance = transformer
                                                    .getShapeWorldPivot(true)
                                                    .distanceTo(player.getEyePosition(1.0F));
                                            shape.putCustomData("distance", distance);
                                        }
                                        transformer.setShapeWorldPivot(
                                                player.getEyePosition(transformer.getTickDelta())
                                                        .add(player.getLookAngle().scale(shape.getCustomData("distance", 5.0)))
                                                        .add(0, -1, 0)
                                        );
                                        transformer.world.position.syncLastToTarget();
                                    } else {
                                        if (shape.getCustomData("isHolding", false))
                                            shape.putCustomData("isHolding", false);
                                    }

                                    shape.setBaseColor(new Color(255, 0, 72, 100));
                                } else {
                                    if (shape.getCustomData("isHolding", false))
                                        shape.putCustomData("isHolding", false);
                                    shape.setBaseColor(new Color(0, 255, 72, 100));
                                }
                            })
                            .build(RenderHint.DYNAMIC)
            );

            ShapeRegistry.add(
                    Compat.id(MOD_ID, "test/demo_obj_outline"),
                    ShapeGenerator.generateObjModelOutline()
                            .pos(at(xPos(), 0, 0))
                            .model(Compat.id(MOD_ID, "models/monkey.obj"))
                            .lineWidth(4.0f)
                            .color(randomColor())
                            .seeThrough(false)
                            .transform((t) -> {
                                float time = client.getGameTime();
                                t.setShapeWorldRotationDegrees(0, time * 5, 0);
                                if (t.getShape().isPlayerLookingAt().hit) {
                                    t.getShape().setBaseColor(new Color(255, 0, 72, 100));
                                } else {
                                    t.getShape().setBaseColor(new Color(0, 255, 72, 100));
                                }
                            })
                            .build(RenderHint.DYNAMIC)
            );

            ShapeRegistry.add(
                    Compat.id(MOD_ID, "test/demo_cone"),
                    ShapeGenerator.generateCone()
                            .pos(at(xPos(), 0, 0))
                            .radius(2.0f)
                            .height(4.0f)
                            .segments(32)
                            .axis(CircleLikeShape.CircleAxis.Y)
                            .color(randomColor())
                            .seeThrough(false)
                            .transform((t) -> {
                                float time = client.getGameTime();
                                t.setShapeWorldRotationDegrees(time, 0, 0);

                                double f = (Math.sin(time * 0.1) + 1) / 2;
                                int seg = (int) (3 + f * 20 - 3);
                                if (t.getShape().isPlayerLookingAt().hit) {
                                    t.getShape().setBaseColor(new Color(0, 255, 149, 100));
                                } else {
                                    t.getShape().setBaseColor(new Color(136, 136, 136, 100));
                                }
                                t.setSegment(Math.max(3, seg));
                            })
                            .build(RenderHint.DYNAMIC)
            );

            float fixedCylX = xPos();
            ShapeRegistry.add(
                    Compat.id(MOD_ID, "test/demo_cylinder"),
                    ShapeGenerator.generateCylinder()
                            .pos(at(fixedCylX, 0, 0))
                            .radius(1.5f)
                            .height(4.0f)
                            .segments(32)
                            .axis(CircleLikeShape.CircleAxis.Z)
                            .color(randomColor())
                            .seeThrough(false)
                            .transform((t) -> {
                                float time = client.getGameTime();

                                double offset = (Math.sin(time * 0.05));
                                t.setShapeLocalPivot(new Vec3(offset * 3, 0, 0));
                                t.setShapeMatrixPivot(new Vec3(0, offset * -2, 0));
                                t.setShapeWorldPivot(at(fixedCylX, 0, offset * 1));
                            })
                            .build(RenderHint.DYNAMIC)
            );

            ShapeRegistry.add(
                    Compat.id(MOD_ID, "test/demo_cone_wire"),
                    ShapeGenerator.generateConeWireframe()
                            .pos(at(xPos(), 0, 0))
                            .radius(2.0f)
                            .height(4.0f)
                            .segments(32)
                            .axis(CircleLikeShape.CircleAxis.Y)
                            .color(randomColor())
                            .seeThrough(false)
                            .width(3)
                            .transform((t) -> {
                                float time = client.getGameTime();
                                t.setShapeWorldRotationDegrees(time, 0, 0);

                                double f = (Math.sin(time * 0.1) + 1) / 2;
                                int seg = (int) (3 + f * 20 - 3);

                                t.setSegment(Math.max(3, seg));
                            })
                            .build(RenderHint.DYNAMIC)
            );

            ShapeRegistry.add(
                    Compat.id(MOD_ID, "test/demo_cylinder_wire"),
                    ShapeGenerator.generateCylinderWireframe()
                            .pos(at(xPos(), 0, 0))
                            .radius(1.5f)
                            .height(4.0f)
                            .segments(32)
                            .axis(CircleLikeShape.CircleAxis.Z)
                            .color(randomColor())
                            .seeThrough(true)
                            .transform((t) -> {
                                float time = client.getGameTime();
                                t.setShapeWorldRotationDegrees(time * 2, time * 5, 0);
                            })
                            .build(RenderHint.DYNAMIC)
            );

            float linex = xPos();
            ShapeRegistry.add(
                    Compat.id(MOD_ID, "test/demo_line"),
                    ShapeGenerator.generateLine()
                            .start(at(linex - 2, 0, 0))
                            .end(at(linex + 2, 4, 0))
                            .lineWidth(3.0f)
                            .color(randomColor())
                            .seeThrough(false)
                            .transform((t) -> {
                                float time = client.getGameTime();
                                t.setStart(at(linex - 2, 0, 0));
                                t.setEnd(at(linex + 2, 4 + (float) Math.sin(time * 0.1) * 2, 0));
                            })
                            .build(RenderHint.DYNAMIC)
            );

            float cx = xPos();
            ShapeRegistry.add(
                    Compat.id(MOD_ID, "test/demo_strip_line"),
                    ShapeGenerator.generateStripLine()
                            .vertexes(generateSpiral(cx, 100, 2.0f, 5.0f))
                            .lineWidth(2.0f)
                            .color(randomColor())
                            .seeThrough(false)
                            .transform((t) -> {
                                float time = client.getGameTime();
                                ((StripLineShape) t.getShape()).setVertexes(generateSpiral(cx, 100, 2.0f, 5.0f, time * 0.05f));
                            })
                            .build(RenderHint.DYNAMIC)
            );

            ShapeRegistry.add(
                    Compat.id(MOD_ID, "test/demo_box_face"),
                    ShapeGenerator.generateBoxFace()
                            .pos(at(xPos(), 0, 0))
                            .size(new Vec3(2, 2, 2))
                            .color(randomColor())
                            .seeThrough(false)
                            .construction(BoxShape.BoxConstructionType.CENTER_AND_DIMENSIONS)
                            .transform((t) -> {
                                float time = client.getGameTime();
                                t.setShapeWorldRotationDegrees(time * 2, time * 3, time * 1.5f);
                            })
                            .build(RenderHint.DYNAMIC)
            );

            float growingBoxX = xPos();
            ShapeRegistry.add(
                    Compat.id(MOD_ID, "test/demo_box_growing"),
                    ShapeGenerator.generateBoxFace()
                            .pos(at(growingBoxX, 2, 0))
                            .size(new Vec3(2, 2, 2))
                            .color(randomColor())
                            .seeThrough(false)
                            .construction(BoxShape.BoxConstructionType.CENTER_AND_DIMENSIONS)
                            .transform((t) -> {
                                boolean big = (client.getGameTime() / 40) % 2 == 0;
                                t.setDimension(big ? new Vec3(4, 4, 4) : new Vec3(2, 2, 2));
                            })
                            .build(RenderHint.DYNAMIC)
            );
            ShapeRegistry.add(
                    Compat.id(MOD_ID, "test/demo_box_growing_target"),
                    ShapeGenerator.generateBoxWireframe()
                            .pos(at(growingBoxX, 2, 0))
                            .size(new Vec3(4, 4, 4))
                            .edgeWidth(2.0f)
                            .color(new Color(255, 255, 255, 255))
                            .seeThrough(false)
                            .construction(BoxShape.BoxConstructionType.CENTER_AND_DIMENSIONS)
                            .build(RenderHint.DYNAMIC)
            );

            float boxWireX = xPos();
            ShapeRegistry.add(
                    Compat.id(MOD_ID, "test/demo_box_wire"),
                    ShapeGenerator.generateBoxWireframe()
                            .aabb(minCorner(at(boxWireX - 2, 0, -2), at(boxWireX + 2, 4, 2)),
                                    maxCorner(at(boxWireX - 2, 0, -2), at(boxWireX + 2, 4, 2)))
                            .edgeWidth(3.0f)
                            .color(randomColor())
                            .seeThrough(true)
                            .construction(BoxShape.BoxConstructionType.CORNERS)
                            .transform((t) -> {
                                float time = client.getGameTime();
                                t.setShapeWorldRotationDegrees(0, time * 4, 0);
                            })
                            .build(RenderHint.DYNAMIC)
            );

            float wireframedBoxX = xPos();
            ShapeRegistry.add(
                    Compat.id(MOD_ID, "test/demo_wireframed_box"),
                    ShapeGenerator.generateWireframedBox()
                            .aabb(minCorner(at(wireframedBoxX - 2, 0, -2), at(wireframedBoxX + 2, 4, 2)),
                                    maxCorner(at(wireframedBoxX - 2, 0, -2), at(wireframedBoxX + 2, 4, 2)))
                            .color(randomColor())
                            .edgeColor(new Color(255, 255, 255, 200))
                            .edgeWidth(2.0f)
                            .seeThrough(false)
                            .lineSeeThrough(false)
                            .construction(BoxShape.BoxConstructionType.CORNERS)
                            .transform((t) -> {
                                float time = client.getGameTime();
                                t.setShapeWorldRotationDegrees(time * 1.5f, time * 2.5f, time * 0.5f);
                            })
                            .build(RenderHint.DYNAMIC)
            );
            ShapeRegistry.add(
                    Compat.id(MOD_ID, "test/demo_text1"),
                    ShapeGenerator.generateText()
                            .pos(at(xPos(), 0, 0))
                            .billBoardMode(TextShape.BillBoardMode.ALL)
                            .seeThrough(true)
                            .shadow(true)
                            .outline(true)
                            .texts("§b§l!TEST!", "§e你好", "§aAWA", "§dBillBoardMode.ALL")
                            .textColors(Color.CYAN, Color.YELLOW, Color.GREEN, Color.MAGENTA)

                            .transform(t -> t.setShapeMatrixPivot(
                                    new Vec3(0, Math.sin(Minecraft.getInstance().level.getGameTime() * 0.05) * 0.3, 0)
                            ))

                            .build()
            );
            generateLineTracker();

            BlockShape blockShape = ShapeGenerator.generateBlock()
                    .pos(at(xPos(), 0, 0))
                    .transform(
                            (t) -> {
                                handleMouseGrab(Minecraft.getInstance().player,
                                        t.getShape(), t);
                            })
                    .block(Blocks.GLASS.defaultBlockState())
                    .light(240)
                    .build();
            ShapeRegistry.add(
                    Compat.id(MOD_ID, "test/demo_block_shape"),
                    blockShape
            );

            ItemShape itemShape = ShapeGenerator.generateItem()
                    .pos(at(xPos(), 0, 0))
                    .transform((t) -> handleMouseGrab(Minecraft.getInstance().player, t.getShape(), t))
                    .itemStack(Items.DRAGON_EGG.getDefaultInstance())
                    .displayMode(/*? if >1.18.2 {*/ ItemDisplayContext/*?} else {*//*ItemTransforms.TransformType*//*?}*/ .FIXED)
                    .light(240)
                    .build();
            ShapeRegistry.add(
                    Compat.id(MOD_ID, "test/demo_item_shape"),
                    itemShape
            );

            EntityShape entityShape = ShapeGenerator.generateEntity()
                    .pos(at(xPos(), 0, 0))
                    .transform((t) -> {
                        handleMouseGrab(Minecraft.getInstance().player, t.getShape(), t);
                        float time = client.getGameTime();
                        t.setShapeWorldRotationDegrees(time * 2, time * 3, time * 1.5f);
                    })
                    .entity(Minecraft.getInstance().player)
                    .light(240)
                    .build();
            ShapeRegistry.add(
                    Compat.id(MOD_ID, "test/demo_entity_shape"),
                    entityShape
            );
            addTickerDemos();

            added = true;
        });
    }

    private static int nextTick(Shape shape) {
        int tick = shape.getCustomData("ticks", 0) + 1;
        shape.putCustomData("ticks", tick);
        return tick;
    }

    private static double pingPong(int tick, double speed, double length) {
        double d = (tick * speed) % (2 * length);
        return d <= length ? d : 2 * length - d;
    }

    private static Shape tickerBox(double forward, Color color, Consumer<Shape> ticker, RenderHint hint) {
        return ShapeGenerator.generateBoxFace()
                .pos(at(0, 0.5, forward))
                .size(new Vec3(1, 1, 1))
                .color(color)
                .construction(BoxShape.BoxConstructionType.CENTER_AND_DIMENSIONS)
                .ticker(ticker)
                .build(hint);
    }

    private static TextShape tickerLabel(double forward, String... lines) {
        return ShapeGenerator.generateText()
                .pos(at(-2, 2, forward))
                .billBoardMode(TextShape.BillBoardMode.ALL)
                .seeThrough(true)
                .shadow(true)
                .texts(lines)
                .build();
    }

    // Checks for A03-gear116: each row shows one thing a ticker must get right.
    private static void addTickerDemos() {
        double smoothRow = 14;
        ShapeRegistry.add(Compat.id(MOD_ID, "test/ticker_smooth"), tickerBox(smoothRow, new Color(0, 200, 255, 200),
                s -> s.setWorldPosition(at(pingPong(nextTick(s), 0.2, 10), 0.5, smoothRow)), RenderHint.DYNAMIC));
        ShapeRegistry.add(Compat.id(MOD_ID, "test/ticker_smooth_label"), tickerLabel(smoothRow,
                "§bDYNAMIC + ticker: 0.2 blocks per tick", "should glide smoothly, no stutter"));

        double staticRow = 20;
        ShapeRegistry.add(Compat.id(MOD_ID, "test/ticker_static"), tickerBox(staticRow, new Color(255, 170, 0, 200),
                s -> s.setWorldPosition(at(pingPong(nextTick(s), 1, 80), 0.5, staticRow)), RenderHint.STATIC));
        ShapeRegistry.add(Compat.id(MOD_ID, "test/ticker_static_label"), tickerLabel(staticRow,
                "§6STATIC + ticker: 1 block per tick over 80 blocks", "jumps each tick; no copy left behind"));

        double stopRow = 26;
        Identifier stoppingId = Compat.id(MOD_ID, "test/ticker_stopping");
        Consumer<Shape> move = s -> s.setWorldPosition(at(pingPong(nextTick(s), 0.2, 10), 0.5, stopRow));
        Shape stopping = tickerBox(stopRow, new Color(120, 255, 120, 200), move, RenderHint.DYNAMIC);
        ShapeRegistry.add(stoppingId, stopping);

        TextShape stopLabel = tickerLabel(stopRow, "", "");
        stopLabel.setTicker(label -> {
            int phase = (nextTick(label) / 60) % 3;
            if (label.getCustomData("phase", -1) == phase) return;
            label.putCustomData("phase", phase);
            TextShape text = (TextShape) label;
            if (phase == 0) {
                ShapeRegistry.add(stoppingId, stopping);
                text.setText(0, "§aticker running");
                text.setText(1, "moves; after removal it resumes where it vanished");
            } else if (phase == 1) {
                stopping.setTicker(null);
                text.setText(0, "§eticker set to null");
                text.setText(1, "must stand still");
            } else {
                stopping.setTicker(move);
                ShapeRegistry.remove(stoppingId);
                text.setText(0, "§cshape removed");
                text.setText(1, "gone; its ticker must not run");
            }
        });
        ShapeRegistry.add(Compat.id(MOD_ID, "test/ticker_stopping_label"), stopLabel);
    }

    private static ArrayList<Vec3> generateSpiral(float centerX, int segments, float radius, float height, float offset) {
        ArrayList<Vec3> points = new ArrayList<>();
        for (int i = 0; i <= segments; i++) {
            float t = i / (float) segments;
            float angle = t * 10 * (float) Math.PI + offset;
            float x = centerX + radius * (float) Math.cos(angle);
            float z = radius * (float) Math.sin(angle);
            float y = t * height;
            points.add(at(x, y, z));
        }
        return points;
    }

    private static List<Vec3> generateSpiral(float centerX, int segments, float radius, float height) {
        return generateSpiral(centerX, segments, radius, height, 0);
    }

    public static void renderTick(PoseStack matrixStack) {
    }

    public static void generateLineTracker() {
        Minecraft mc = Minecraft.getInstance();
        Shape anchor1 = ShapeGenerator.generateSphere()
                .pos(at(xPos(), 0, 0))
                .radius(0.1f)
                .segments(16)
                .color(new Color(0, 0, 1, 0.5f))
                .seeThrough(false)
                .transform((transformer) -> {
                    Shape shape = transformer.getShape();
                    handleMouseGrab(mc.player, shape, transformer);

                })
                .build(RenderHint.DYNAMIC);
        Shape anchor2 = ShapeGenerator.generateSphere()
                .pos(at(xPos(), 0, 0))
                .radius(0.1f)
                .segments(16)
                .color(new Color(1, 0, 0, 0.5f))
                .seeThrough(false)
                .transform((transformer) -> {
                    Shape shape = transformer.getShape();
                    handleMouseGrab(mc.player, shape, transformer);
                })
                .build(RenderHint.DYNAMIC);

        Shape line = ShapeGenerator.generateLine()
                .pos(at(0, 0, 0))
                .start(anchor1.getTransformer().getShapeWorldPivot(false))
                .end(anchor2.getTransformer().getShapeWorldPivot(false))
                .lineWidth(2.1f)
                .color(Color.WHITE)
                .seeThrough(false)
                .transform((transformer) -> {
                    LineShape shape = (LineShape) transformer.getShape();
                    shape.forceSetStart(anchor1.getTransformer().getShapeWorldPivot(false));
                    shape.forceSetEnd(anchor2.getTransformer().getShapeWorldPivot(false));
                })
                .build(RenderHint.DYNAMIC);

        Shape text = ShapeGenerator.generateText()
                .pos(at(xPos(), 0, 0))
                .billBoardMode(TextShape.BillBoardMode.ALL)
                .seeThrough(true)
                .shadow(true)
                .outline(false)
                .texts("-")
                .textColors(Color.CYAN, Color.YELLOW, Color.GREEN, Color.MAGENTA)
                .transform(t -> {
                    Vec3 start = ((TwoPointsLineShape.TwoPointsLineTransformer) line.getTransformer()).getStart(true);
                    Vec3 end = ((TwoPointsLineShape.TwoPointsLineTransformer) line.getTransformer()).getEnd(true);
                    Entity player = Minecraft.getInstance().player;
                    if (player == null) return;
                    Vec3 eyePos = player.getEyePosition(t.getTickDelta());
                    Vec3 lineDir = end.subtract(start);
                    double lineLength = lineDir.length();
                    if (lineLength < 0.001) {
                        t.setShapeMatrixPivot(start.add(0, 0.1, 0));
                        return;
                    }
                    Vec3 toEye = eyePos.subtract(start);
                    double proj = toEye.dot(lineDir) / (lineLength * lineLength);
                    proj = Math.max(0.0, Math.min(1.0, proj));
                    Vec3 closestPoint = start.add(lineDir.scale(proj));
                    Vec3 labelOffset = new Vec3(0, 0.3, 0);
                    Vec3 towardsPlayer = eyePos.subtract(closestPoint).normalize().scale(0.15);
                    Vec3 finalPos = closestPoint.add(labelOffset).add(towardsPlayer.yRot((float) Math.toRadians(15)));
                    t.setShapeWorldPivot(finalPos);
                    t.world.syncLastToTarget();
                    double d = anchor1.getTransformer().getWorldPivot().distanceTo(anchor2.getTransformer().getWorldPivot());
                    ((TextShape) t.getShape()).setText(0, "Distance : " + String.format("%.2f", d));
                })
                .build();

        ShapeRegistry.add(
                Compat.id(MOD_ID, "test/demo_a1"),
                anchor1
        );
        ShapeRegistry.add(
                Compat.id(MOD_ID, "test/demo_a2"),
                anchor2
        );
        ShapeRegistry.add(
                Compat.id(MOD_ID, "test/demo_l1"),
                line
        );
        ShapeRegistry.add(
                Compat.id(MOD_ID, "test/demo_t1"),
                text
        );
    }

    public static void handleMouseGrab(Player player, Shape shape, DefaultTransformer transformer) {
        Minecraft mc = Minecraft.getInstance();
        boolean isLeftPressed = mc./*? if >=26.4 {*//*options.keyAttack.isDown()*//*?} else {*/mouseHandler.isLeftPressed()/*?}*/;
        boolean wasHolding = shape.getCustomData("isHolding", false);
        boolean isLookingAt = shape.isPlayerLookingAt().hit;
        if (!wasHolding) shape.putCustomData("color", shape.getBaseColor());
        boolean shouldHold = wasHolding || (isLeftPressed && isLookingAt);
        if (shouldHold && !wasHolding) {
            double distance = transformer.getShapeWorldPivot(true)
                    .distanceTo(player.getEyePosition(1.0F));
            shape.putCustomData("grabDistance", distance);
            shape.putCustomData("isHolding", true);
        }
        if (isLeftPressed && shape.getCustomData("isHolding", false)) {
            double savedDistance = shape.getCustomData("grabDistance", 4.0);
            Vec3 eyePos = player.getEyePosition(transformer.getTickDelta());
            Vec3 look = player.getLookAngle();

            Vec3 targetPos = eyePos.add(look.scale(savedDistance));

            transformer.setShapeWorldPivot(targetPos);
            transformer.world.position.syncLastToTarget();
            shape.setBaseColor(new Color(255, 255, 255, 200));
        } else if (!isLeftPressed && wasHolding) {
            shape.putCustomData("isHolding", false);
            shape.putCustomData("grabDistance", null);
            shape.setBaseColor(shape.getCustomData("color", Color.WHITE));
        } else if (!isLeftPressed) {
            shape.setBaseColor(shape.getCustomData("color", Color.WHITE));
        }
    }

    public static void rotate(BoxLikeShape.BoxTransformer boxTransformer, Shape shape) {

        float gameTime = Minecraft.getInstance().level.getGameTime();
        float rotationAngle = (gameTime % 3600) * 2f;
        boxTransformer.setShapeWorldRotationDegrees(rotationAngle, rotationAngle, rotationAngle);
    }

    public static void removeEntity(int entityId) {
        ShapeRegistry.removeAll(Compat.id(MOD_ID, "entity_tracker_" + entityId));
    }
}
