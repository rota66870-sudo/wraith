package com.venice.wraith.core;

public class Setting {

    public enum Type { NUMBER, BOOL }

    private final String name;
    private final Type type;
    private float value, min, max, step;
    private boolean flag;

    public Setting(String name, float def, float min, float max, float step) {
        this.name = name; this.type = Type.NUMBER;
        this.value = def; this.min = min; this.max = max; this.step = step;
    }

    public Setting(String name, boolean def) { this.name = name; this.type = Type.BOOL; this.flag = def; }

    public String getName() { return name; }
    public boolean isBool() { return type == Type.BOOL; }
    public float getValue() { return value; }
    public float getMin() { return min; }
    public float getMax() { return max; }
    public boolean getFlag() { return flag; }
    public void setFlag(boolean b) { this.flag = b; }
    public void toggle() { this.flag = !this.flag; }

    public void setValue(float v) {
        v = Math.max(min, Math.min(max, v));
        if (step > 0f) v = Math.round(v / step) * step;
        this.value = v;
    }

    public float percent() { return (value - min) / (max - min); }
}
