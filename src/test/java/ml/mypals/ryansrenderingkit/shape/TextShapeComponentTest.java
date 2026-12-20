package ml.mypals.ryansrenderingkit.shape;

import ml.mypals.ryansrenderingkit.builders.shapeBuilders.ShapeGenerator;
import ml.mypals.ryansrenderingkit.era.Era;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.TextShape;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TextShapeComponentTest {
    private static Component red(String text) {
        return Era.BACKEND.textRenderer().literal(text).withStyle(ChatFormatting.RED);
    }

    /** Each character, after "!" when it is drawn in red. */
    private static String drawn(TextShape shape, int line) {
        StringBuilder out = new StringBuilder();
        //? if >=1.16 {
        shape.getRenderMessages()[line].accept((index, style, codePoint) -> {
            if (style.getColor() != null && style.getColor().getValue() == 0xFF5555) out.append('!');
            out.appendCodePoint(codePoint);
            return true;
        });
        //?} else {
        /*boolean red = false;
        String text = shape.getRenderMessages()[line];
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == '\u00a7') {
                red = text.charAt(++i) == 'c';
            } else {
                out.append(red ? "!" : "").append(text.charAt(i));
            }
        }
        *///?}
        return out.toString();
    }

    @Test
    void builderKeepsStyleAndOrder() {
        TextShape shape = ShapeGenerator.generateText()
                .texts("a").addText(red("b")).addText("\u00a7cc").addText("d", Color.BLUE).build();
        assertEquals(Arrays.asList("a", "b", "\u00a7cc", "d"), shape.contents);
        assertEquals("a", drawn(shape, 0));
        assertEquals("!b", drawn(shape, 1));
        assertEquals("!c", drawn(shape, 2));
        assertEquals(Arrays.asList(Color.WHITE, Color.WHITE, Color.WHITE, Color.BLUE), shape.colors);
    }

    @Test
    void setTextSwitchesBetweenStyledAndPlain() {
        TextShape shape = ShapeGenerator.generateText().texts("x").build();
        assertEquals("x", drawn(shape, 0));
        shape.setText(0, red("x"));
        assertEquals("!x", drawn(shape, 0));
        shape.setText(0, "x");
        assertEquals("x", drawn(shape, 0));
    }

    @Test
    void editingContentsKeepsStyleWithItsLine() {
        TextShape shape = ShapeGenerator.generateText().texts(Era.BACKEND.textRenderer().literal("x"), red("x")).build();
        assertEquals("!x", drawn(shape, 1));
        shape.contents.remove(0);
        assertEquals("!x", drawn(shape, 0));
        shape.contents.set(0, "y");
        assertEquals("y", drawn(shape, 0));
    }
}
