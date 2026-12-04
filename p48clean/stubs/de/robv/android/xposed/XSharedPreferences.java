package de.robv.android.xposed;

import java.io.File;

public class XSharedPreferences {

    public XSharedPreferences(File prefFile) {
    }

    public XSharedPreferences(String packageName) {
    }

    public XSharedPreferences(String packageName, String prefFileName) {
    }

    public boolean contains(String key) {
        return false;
    }

    public String getString(String key, String defValue) {
        return defValue;
    }

    public boolean getBoolean(String key, boolean defValue) {
        return defValue;
    }

    public void reload() {
    }
}
