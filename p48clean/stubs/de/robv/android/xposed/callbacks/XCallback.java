package de.robv.android.xposed.callbacks;

import de.robv.android.xposed.IXposedMod;

public abstract class XCallback implements IXposedMod {
    public static final int PRIORITY_DEFAULT = 50;
    public final int priority;

    public XCallback() {
        this.priority = PRIORITY_DEFAULT;
    }

    public XCallback(int priority) {
        this.priority = priority;
    }

    public static class Param {
        public Param() {
        }
    }
}
