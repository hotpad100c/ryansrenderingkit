package ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn;

import ml.mypals.ryansrenderingkit.shape.RenderHint;
import com.mojang.blaze3d.vertex.PoseStack;
import ml.mypals.ryansrenderingkit.builders.vertexBuilders.VertexBuilder;
import ml.mypals.ryansrenderingkit.era.Era;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.basics.tags.EmptyMesh;
import ml.mypals.ryansrenderingkit.transform.shapeTransformers.DefaultTransformer;
import net.minecraft.network.chat.Component;
//? if >=1.16 {
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;
//?}
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.awt.*;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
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
    private List<String> renderedContents = new ArrayList<>();
    // Keyed by the String instance in contents, so a line keeps its style when callers edit that public list.
    private final Map<String, Component> styledLines = new IdentityHashMap<>();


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
        if (this.renderMessages == null || !this.renderedContents.equals(contents)) {
            Component[] components = this.getMessages();
            this.renderMessages = new /*? if >=1.16 {*/FormattedCharSequence/*?} else {*//*String*//*?}*/[components.length];
            for (int i = 0; i < components.length; i++) {
                this.renderMessages[i] = components[i]./*? if >=1.16 {*/getVisualOrderText()/*?} else {*//*getColoredString()*//*?}*/;
            }
            this.renderedContents = new ArrayList<>(contents);
        }

        return this.renderMessages;
    }

    public /*? if >=1.16 {*/MutableComponent/*?} else {*//*Component*//*?}*/[] getMessages() {
        /*? if >=1.16 {*/MutableComponent/*?} else {*//*Component*//*?}*/[] components = new /*? if >=1.16 {*/MutableComponent/*?} else {*//*Component*//*?}*/[contents.size()];
        for (int i = 0; i < contents.size(); i++) {
            Component styled = styledLines.get(contents.get(i));
            components[i] = styled == null
                    ? Era.BACKEND.textRenderer().literal(contents.get(i))
                    : styled/*? if >=1.16 {*/.copy()/*?}*/;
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
            styledLines.remove(contents.set(line, text));
            renderMessages = null;
        }
    }

    /** Draws the line with the component's own style; {@link #setColor} applies where it sets no color. */
    public void setText(int line, Component text) {
        if (line >= 0 && line < contents.size()) {
            String plain = new String(text.getString());
            setText(line, plain);
            styledLines.put(plain, text);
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