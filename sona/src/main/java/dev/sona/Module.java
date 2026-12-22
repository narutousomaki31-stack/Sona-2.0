package dev.sona;

public class Module {
    public final String name, category, label;
    public final float min, max;
    public boolean enabled;
    public int key = -1;
    public float value;
    public transient boolean down, expanded;
    public transient float anim;

    Module(String name, String category, String label, float value, float min, float max) {
        this.name = name; this.category = category; this.label = label;
        this.value = value; this.min = min; this.max = max;
    }
}
