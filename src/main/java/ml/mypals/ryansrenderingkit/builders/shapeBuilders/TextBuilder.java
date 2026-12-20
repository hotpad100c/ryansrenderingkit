package ml.mypals.ryansrenderingkit.builders.shapeBuilders;

import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.TextShape;
import ml.mypals.ryansrenderingkit.transform.shapeTransformers.DefaultTransformer;
import net.minecraft.network.chat.Component;

import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TextBuilder extends BaseBuilder<TextBuilder, DefaultTransformer> {
    private List<String> texts = new ArrayList<>();
    private final Map<Integer, Component> styledTexts = new HashMap<>();
    private List<Color> textColors = new ArrayList<>();
    private TextShape.BillBoardMode billBoardMode = TextShape.BillBoardMode.FIXED;
    private boolean shadow = true;
    private boolean outline = false;


    public TextBuilder texts(List<String> texts) {
        this.texts = new ArrayList<>(texts);
        this.styledTexts.clear();
        return this;
    }

    public TextBuilder texts(String... texts) {
        return texts(Arrays.asList(texts));
    }

    public TextBuilder texts(Component... texts) {
        return components(Arrays.asList(texts));
    }

    public TextBuilder components(List<? extends Component> texts) {
        texts(Collections.emptyList());
        texts.forEach(this::addText);
        return this;
    }

    /** The component's own color wins over the line color. */
    public TextBuilder addText(Component text) {
        this.styledTexts.put(this.texts.size(), text);
        return addText(text.getString());
    }

    public TextBuilder addText(Component text, Color color) {
        this.styledTexts.put(this.texts.size(), text);
        return addText(text.getString(), color);
    }

    public TextBuilder addText(String text) {
        this.texts.add(text);
        return this;
    }

    public TextBuilder addText(String text, Color color) {
        while (this.textColors.size() < this.texts.size()) this.textColors.add(Color.WHITE);
        this.texts.add(text);
        this.textColors.add(color);
        return this;
    }

    public TextBuilder textColors(List<Color> colors) {
        this.textColors = new ArrayList<>(colors);
        return this;
    }

    public TextBuilder textColors(Color... colors) {
        this.textColors = new ArrayList<>(Arrays.asList(colors));
        return this;
    }

    public TextBuilder billBoardMode(TextShape.BillBoardMode mode) {
        this.billBoardMode = mode != null ? mode : TextShape.BillBoardMode.FIXED;
        return this;
    }

    public TextBuilder shadow(boolean shadow) {
        this.shadow = shadow;
        return this;
    }

    public TextBuilder outline(boolean outline) {
        this.outline = outline;
        return this;
    }

    /** @deprecated The hint is ignored; use {@link #build()}. */
    @Override
    @Deprecated
    public TextShape build(RenderHint hint) {
        return build();
    }

    /** @deprecated The type is ignored; use {@link #build()}. */
    @Override
    @Deprecated
    public TextShape build(Shape.RenderingType type) {
        return build();
    }

    public TextShape build() {
        if (textColors.isEmpty() || textColors.size() < texts.size()) {
            List<Color> colors = new ArrayList<>(texts.size());
            colors.addAll(textColors);
            while (colors.size() < texts.size()) {
                colors.add(Color.WHITE);
            }
            textColors = colors;
        }

        TextShape shape = new TextShape(
                RenderHint.DYNAMIC,
                getTransformer(),
                center,
                Collections.unmodifiableList(texts),
                Collections.unmodifiableList(textColors),
                billBoardMode,
                seeThrough,
                shadow,
                outline
        );
        styledTexts.forEach(shape::setText);
        return withTicker(shape);
    }

}