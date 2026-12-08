package ml.mypals.ryansrenderingkit.shapeManagers;

import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.render.RenderLayer;
import ml.mypals.ryansrenderingkit.shape.box.BoxFaceShape;
import ml.mypals.ryansrenderingkit.shape.cylinder.CylinderWireframeShape;
import ml.mypals.ryansrenderingkit.shape.line.LineShape;
import ml.mypals.ryansrenderingkit.shape.minecraftBuiltIn.TextShape;
import ml.mypals.ryansrenderingkit.utils.Compat;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShapeRegistryTest {
    abstract static class CustomLine extends LineShape {
        CustomLine() {
            super((RenderHint) null, null, null, null, null, 0, false);
        }
    }

    abstract static class CustomText extends TextShape {
        CustomText() {
            super((RenderHint) null, null, null, null, null, null, false, false, false);
        }
    }

    abstract static class CustomBoxFace extends BoxFaceShape {
        CustomBoxFace() {
            super((RenderHint) null, null, null, null, null, false, null);
        }
    }

    @BeforeAll
    static void registerDefaults() {
        ShapeRegistry.registerDefaults();
    }

    @Test
    void registeredClassesKeepTheirLayer() {
        assertSame(RenderLayer.LINES, ShapeRegistry.layerFor(LineShape.class));
        assertSame(RenderLayer.LINES, ShapeRegistry.layerFor(CylinderWireframeShape.class));
        assertSame(RenderLayer.OBJECTS, ShapeRegistry.layerFor(TextShape.class));
    }

    @Test
    void userSubclassesFollowTheirNearestRegisteredParent() {
        assertSame(RenderLayer.LINES, ShapeRegistry.layerFor(CustomLine.class));
        assertSame(RenderLayer.OBJECTS, ShapeRegistry.layerFor(CustomText.class));
        assertSame(RenderLayer.TRIANGLES, ShapeRegistry.layerFor(CustomBoxFace.class));
    }

    @Test
    void removalByRootMatchesWholePathSegmentsInTheSameNamespace() {
        Identifier root = Compat.id("mod", "foo");
        assertTrue(ShapeRegistry.isUnder(Compat.id("mod", "foo"), root));
        assertTrue(ShapeRegistry.isUnder(Compat.id("mod", "foo/bar"), root));
        assertFalse(ShapeRegistry.isUnder(Compat.id("mod", "foobar"), root));
        assertFalse(ShapeRegistry.isUnder(Compat.id("other", "foo/bar"), root));
        assertTrue(ShapeRegistry.isUnder(Compat.id("mod", "foo/bar"), Compat.id("mod", "foo/")));
    }
}
