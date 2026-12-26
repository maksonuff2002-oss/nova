package dev.nova.render;

/** Экспоненциальное сглаживание, не зависящее от FPS. */
public final class Animation {
    private final float speed;
    private float value;
    private long last = System.nanoTime();

    public Animation(float speed, float initial) {
        this.speed = speed;
        this.value = initial;
    }

    public float update(float target) {
        long now = System.nanoTime();
        float dt = Math.min((now - last) / 1_000_000_000f, 0.1f);
        last = now;
        value += (target - value) * (1f - (float) Math.exp(-speed * dt));
        if (Math.abs(target - value) < 0.001f) value = target;
        return value;
    }

    public float get() { return value; }
    public void set(float v) { value = v; last = System.nanoTime(); }
}
