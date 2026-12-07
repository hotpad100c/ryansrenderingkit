package ml.mypals.ryansrenderingkit.transform.valueTransformers;

public abstract class ValueTransformer<T> {

    protected T last;
    protected T target;
    protected T current;

    public void update(float delta) {
        // When the target was set back to the last value, interpolating fully lands current exactly on it.
        updateVariables(last.equals(target) ? 1f : delta);
    }

    public abstract void updateVariables(float delta);

    public abstract void syncLastToTarget();

    public T getValue(boolean lerp) {
        return lerp ? current : target;
    }

    public boolean async() {
        return !current.equals(target);
    }

    protected abstract void setTarget(T value);
}