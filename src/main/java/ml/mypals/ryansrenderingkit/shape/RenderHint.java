package ml.mypals.ryansrenderingkit.shape;

/** How a shape is drawn: rebuilt every frame, or cached until it changes. */
public enum RenderHint {
    DYNAMIC,
    STATIC;

    @SuppressWarnings("deprecation")
    public Shape.RenderingType toRenderingType() {
        return this == STATIC ? Shape.RenderingType.BUFFERED : Shape.RenderingType.BATCH;
    }
}
