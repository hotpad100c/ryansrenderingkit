package ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn;

import ml.mypals.ryansrenderingkit.shape.RenderHint;
import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.era.Era;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.basics.tags.EmptyMesh;
import ml.mypals.ryansrenderingkit.transform.shapeTransformers.DefaultTransformer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
//? if >=1.16 {
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;
//?} else {
/*import net.minecraft.network.chat.Component;
*///?}
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class TextShape extends Shape implements EmptyMesh {

    public ArrayList<String> contents = new ArrayList<>();
    public ArrayList<Color> colors = new ArrayList<>();
    public boolean shadow;
    public boolean outline;

    public Color backgroundColor = new Color(0, 0, 0, 0);
    public BillBoardMode billBoardMode = BillBoardMode.ALL;
    @Nullable
    private /*? if >=1.16 {*/FormattedCharSequence/*?} else {*//*String*//*?}*/[] renderMessages;


    public enum BillBoardMode {
        FIXED, VERTICAL, HORIZONTAL, ALL
    }

    public TextShape(RenderHint hint,
                     Consumer<DefaultTransformer> transform,
                     Vec3 center, List<String> texts, List<Color> textColors,
                     Color backgroundColor,
                     BillBoardMode mode, boolean seeThrough,
                     boolean shadow, boolean outline) {
        super(hint, transform, Color.white, center, seeThrough);
        this.contents.addAll(texts);
        this.colors.addAll(textColors);
        this.billBoardMode = mode;
        this.shadow = shadow;
        this.outline = outline;
        this.backgroundColor = backgroundColor;

        getTransformer().setShapeWorldPivot(center);

        syncLastToTarget();
    }

    /** @deprecated Use the constructor that takes a {@link RenderHint}. */
    @Deprecated
    public TextShape(RenderingType type,
                     Consumer<DefaultTransformer> transform,
                     Vec3 center, List<String> texts, List<Color> textColors,
                     Color backgroundColor,
                     BillBoardMode mode, boolean seeThrough,
                     boolean shadow, boolean outline) {
        this(type.hint(), transform, center, texts, textColors, backgroundColor, mode, seeThrough, shadow, outline);
        this.type = type;
    }

    public TextShape(RenderHint hint,
                     Consumer<DefaultTransformer> transform,
                     Vec3 center, List<String> texts, List<Color> textColors,
                     BillBoardMode mode, boolean seeThrough, boolean shadow, boolean outline) {

        this(hint, transform, center, texts, textColors, new Color(0, 0, 0, 0), mode, seeThrough, shadow, outline);
    }

    /** @deprecated Use the constructor that takes a {@link RenderHint}. */
    @Deprecated
    public TextShape(RenderingType type,
                     Consumer<DefaultTransformer> transform,
                     Vec3 center, List<String> texts, List<Color> textColors,
                     BillBoardMode mode, boolean seeThrough, boolean shadow, boolean outline) {
        this(type.hint(), transform, center, texts, textColors, mode, seeThrough, shadow, outline);
        this.type = type;
    }

    @Override
    protected void generateRawGeometry(boolean lerp) {
        getModelVertexes().clear();
    }

    public /*? if >=1.16 {*/FormattedCharSequence/*?} else {*//*String*//*?}*/[] getRenderMessages() {
        if (this.renderMessages == null || this.renderMessages.length != contents.size()) {
            //? if >=1.16 {
            Minecraft mc = Minecraft.getInstance();
            Font font = mc.font;
            this.renderMessages = new FormattedCharSequence[contents.size()];
            MutableComponent[] components = this.getMessages();
            for (int i = 0; i < components.length; i++) {
                List<FormattedCharSequence> lines = font.split(components[i], Integer.MAX_VALUE);
                this.renderMessages[i] = lines.isEmpty() ? FormattedCharSequence.EMPTY : lines.get(0);
            }
            //?} else {
            /*this.renderMessages = contents.toArray(new String[0]);
            *///?}
        }

        return this.renderMessages;
    }

    public /*? if >=1.16 {*/MutableComponent/*?} else {*//*Component*//*?}*/[] getMessages() {
        /*? if >=1.16 {*/MutableComponent/*?} else {*//*Component*//*?}*/[] components = new /*? if >=1.16 {*/MutableComponent/*?} else {*//*Component*//*?}*/[contents.size()];
        for (int i = 0; i < contents.size(); i++) {
            components[i] = Era.BACKEND.textRenderer().literal(contents.get(i));
        }
        return components;
    }

    @Override
    protected void drawInternal(VertexBuilder builder) {
        Era.BACKEND.textRenderer().draw(this, builder);
    }

    @Override
    public void beforeDraw(PoseStack poseStack, float deltaTime, boolean camSpace) {
        super.beforeDraw(poseStack, deltaTime, camSpace);
        Era.BACKEND.textRenderer().orient(this, poseStack);
    }

    /** Lines are numbered from 0, like {@link #setColor}. */
    public void setText(int line, String text) {
        if (line >= 0 && line < contents.size()) {
            contents.set(line, text);
            renderMessages = null;
        }
    }

    public void setColor(int line, Color color) {
        while (colors.size() <= line) colors.add(Color.WHITE);
        colors.set(line, color);
    }

    public void setBillboardMode(BillBoardMode mode) {
        this.billBoardMode = mode;
    }
}