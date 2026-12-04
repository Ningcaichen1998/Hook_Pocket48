package com.pocket48.clean;

import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

import java.util.Set;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XSharedPreferences;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/**
 * 口袋48 极简观看：按 view id 隐藏直播界面里的杂项。
 *
 * 注意：类加载发生在主线程 Looper 就绪之前，<clinit> 里不能碰 Handler/Looper，
 * 否则整个模块类加载失败（LSPosed 会报 Failed to load class MainHook）。
 * 也不能用 ContentProvider 跨应用读配置：Android 11+ 包可见性会直接报 Unknown authority。
 *
 * 思路：
 * 1) 用 XSharedPreferences 读取本模块设置进程写入的分组配置；
 * 2) hook View#setVisibility，凡是被配置为隐藏的 id 一律改写成 GONE（防止界面自己又把控件显示出来）；
 * 3) hook Activity 生命周期，在直播页里周期性遍历视图树，把 xml 里默认 VISIBLE 的控件也收掉。
 */
public class MainHook implements IXposedHookLoadPackage {

    private static final String TAG = "[P48Clean] ";

    private static boolean sConfigLoaded = false;
    private static boolean sDumped = false;
    private static Context sAppCtx;

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!CleanConfig.PKG.equals(lpparam.packageName)) {
            return;
        }
        String proc = lpparam.processName;
        if (proc != null && !proc.equals(lpparam.packageName)) {
            return; // 只处理主进程
        }
        try {
            hookSetVisibility();
            hookChatSystem();
            hookActivity();
            XposedBridge.log(TAG + "loaded v2.0");
        } catch (Throwable t) {
            XposedBridge.log(TAG + "init failed");
            XposedBridge.log(t);
        }
    }

    private static void hookSetVisibility() {
        XposedHelpers.findAndHookMethod(View.class, "setVisibility", int.class, new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                try {
                    if (CleanConfig.isEmpty()) {
                        return;
                    }
                    Object arg = param.args[0];
                    if (!(arg instanceof Integer) || (Integer) arg == View.GONE) {
                        return;
                    }
                    View view = (View) param.thisObject;
                    if (view == null) {
                        return;
                    }
                    int id = view.getId();
                    if (id == View.NO_ID) {
                        if (CleanConfig.isHiddenClass(view.getClass().getName())) {
                            param.args[0] = View.GONE;
                        }
                        return;
                    }
                    if (CleanConfig.isHiddenName(CleanConfig.nameOf(view.getResources(), id))) {
                        param.args[0] = View.GONE;
                    }
                } catch (Throwable ignored) {
                }
            }
        });
    }

    /** 聊天里的系统公告长文本块：按文案识别，把所在的 RecyclerView 条目收掉 */
    private static void hookChatSystem() {
        XposedHelpers.findAndHookMethod(android.widget.TextView.class, "setText", CharSequence.class,
                new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        try {
                            if (!CleanConfig.isGroupEnabled("chat_system")) {
                                return;
                            }
                            Object text = param.args[0];
                            if (!(text instanceof CharSequence)) {
                                return;
                            }
                            android.widget.TextView tv = (android.widget.TextView) param.thisObject;
                            if (tv == null || tv.getId() == View.NO_ID) {
                                return;
                            }
                            if (!"damu_text".equals(CleanConfig.nameOf(tv.getResources(), tv.getId()))) {
                                return;
                            }
                            CharSequence cs = (CharSequence) text;
                            int n = cs.length();
                            boolean sys = n >= 8 && cs.charAt(0) == '系' && cs.charAt(1) == '统'
                                    && cs.charAt(2) == '公' && cs.charAt(3) == '告';
                            if (sys && !sSysLogged) {
                                sSysLogged = true;
                                XposedBridge.log(TAG + "sysmsg id="
                                        + CleanConfig.nameOf(tv.getResources(), tv.getId())
                                        + " chain=" + chainOf(tv));
                            }
                            markChatItem(tv, sys);
                        } catch (Throwable ignored) {
                        }
                    }
                });
    }

    private static final java.util.WeakHashMap<View, Boolean> HIDDEN_ITEMS =
            new java.util.WeakHashMap<View, Boolean>();
    private static boolean sSysLogged = false;

    private static boolean isRecycler(Object o) {
        Class<?> c = o.getClass();
        for (int i = 0; i < 10 && c != null; i++) {
            String n = c.getName();
            if (n != null && n.startsWith("androidx.recyclerview.widget.RecyclerView")) {
                return true;
            }
            c = c.getSuperclass();
        }
        return false;
    }

    private static String chainOf(View v) {
        StringBuilder sb = new StringBuilder();
        View cur = v;
        for (int i = 0; i < 8 && cur != null; i++) {
            int id = cur.getId();
            sb.append(cur.getClass().getSimpleName()).append('(');
            sb.append(id == View.NO_ID ? "-" : CleanConfig.nameOf(cur.getResources(), id));
            sb.append(')');
            android.view.ViewParent p = cur.getParent();
            if (!(p instanceof View)) {
                break;
            }
            sb.append(" < ");
            cur = (View) p;
        }
        return sb.toString();
    }

    private static void markChatItem(View textView, boolean hide) {
        View item = textView;
        for (int i = 0; i < 8; i++) {
            android.view.ViewParent p = item.getParent();
            if (!(p instanceof View)) {
                return;
            }
            if (isRecycler(p)) {
                if (hide) {
                    HIDDEN_ITEMS.put(item, Boolean.TRUE);
                    if (item.getVisibility() != View.GONE) {
                        item.setVisibility(View.GONE);
                    }
                } else if (HIDDEN_ITEMS.remove(item) != null) {
                    item.setVisibility(View.VISIBLE);
                }
                return;
            }
            item = (View) p;
        }
    }

    private static void hookActivity() {
        XposedHelpers.findAndHookMethod(Activity.class, "onCreate", android.os.Bundle.class, new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                try {
                    Activity a = (Activity) param.thisObject;
                    if (a == null) {
                        return;
                    }
                    ensureConfig(a);
                    schedule(a);
                } catch (Throwable ignored) {
                }
            }
        });

        XposedHelpers.findAndHookMethod(Activity.class, "onResume", new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                try {
                    Activity a = (Activity) param.thisObject;
                    if (a == null) {
                        return;
                    }
                    ensureConfig(a);
                    if (isLiveActivity(a)) {
                        reloadConfig();
                    }
                    schedule(a);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static boolean isLiveActivity(Activity a) {
        String n = a.getClass().getName();
        return n != null && n.startsWith("com.pocket.snh48.live.ui.play");
    }

    private static void schedule(Activity a) {
        if (!isLiveActivity(a) || CleanConfig.isEmpty()) {
            return;
        }
        try {
            View decor = a.getWindow().getDecorView();
            // 用 decorView 的 postDelayed 挂在主线程，避免在静态初始化里取 Handler
            decor.postDelayed(new ApplyTask(a), 150L);
        } catch (Throwable t) {
            XposedBridge.log(TAG + "schedule failed: " + t);
        }
    }

    private static void ensureConfig(Context ctx) {
        if (sConfigLoaded) {
            return;
        }
        sAppCtx = ctx;
        reloadConfig();
    }

    /** 用 LSPosed 的 XSharedPreferences 读设置进程写入的分组（跨应用读文件由框架代理，不受包可见性限制） */
    private static void reloadConfig() {
        Set<String> groups = null;
        try {
            XSharedPreferences sp = new XSharedPreferences(CleanConfig.MODULE_PKG, CleanConfig.PREFS);
            if (sp.contains(CleanConfig.KEY_GROUPS)) {
                groups = CleanConfig.parse(sp.getString(CleanConfig.KEY_GROUPS, ""));
            }
        } catch (Throwable t) {
            XposedBridge.log(TAG + "xsp failed: " + t);
        }
        if (groups == null) {
            groups = CleanConfig.presetSet(); // 没保存过设置时用默认极简
        }
        CleanConfig.setEnabled(groups);
        sConfigLoaded = true;
        XposedBridge.log(TAG + "config=" + groups);
    }

    /** 周期性重扫视图树：xml 默认可见的控件、被界面重新显示出来的控件都能被收掉 */
    private static final class ApplyTask implements Runnable {
        private final Activity activity;
        private int ticks;

        ApplyTask(Activity activity) {
            this.activity = activity;
        }

        @Override
        public void run() {
            try {
                if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
                    return;
                }
                apply(activity);
                if (ticks == 0 || ticks == 8) {
                    dumpTree(activity);
                }
                if (++ticks < 900) { // 约 10 分钟
                    View decor = activity.getWindow().getDecorView();
                    decor.postDelayed(this, 700L);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void apply(Activity a) {
        if (CleanConfig.isEmpty()) {
            return;
        }
        View root = null;
        try {
            root = a.getWindow().getDecorView();
        } catch (Throwable ignored) {
        }
        walk(root, 0);
    }

    private static void walk(View v, int depth) {
        if (v == null || depth > 40) {
            return;
        }
        try {
            if (CleanConfig.isHiddenClass(v.getClass().getName())) {
                if (v.getVisibility() != View.GONE) {
                    v.setVisibility(View.GONE);
                }
                return;
            }
            int id = v.getId();
            if (id != View.NO_ID) {
                String name = CleanConfig.nameOf(v.getResources(), id);
                if (CleanConfig.isHiddenName(name)) {
                    if (v.getVisibility() != View.GONE) {
                        v.setVisibility(View.GONE);
                    }
                    return; // 容器已隐藏，不必再往下走
                }
            }
            if (v instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) v;
                int n = g.getChildCount();
                for (int i = 0; i < n; i++) {
                    walk(g.getChildAt(i), depth + 1);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /** 调试：把直播页当前视图树写到应用自己的外部目录，便于核对还有哪些控件没被隐藏 */
    private static void dumpTree(Activity a) {
        try {
            StringBuilder sb = new StringBuilder(32768);
            sb.append("activity=").append(a.getClass().getName()).append('\n');
            sb.append("hidden=").append(CleanConfig.debugHidden()).append('\n');
            dumpView(a.getWindow().getDecorView(), 0, sb);

            String path = null;
            try {
                java.io.File dir = a.getExternalFilesDir(null);
                if (dir != null) {
                    path = writeFile(new java.io.File(dir, "p48clean_tree.txt"), sb.toString());
                }
            } catch (Throwable ignored) {
            }
            if (path == null) {
                path = writeFile(new java.io.File(a.getFilesDir(), "p48clean_tree.txt"), sb.toString());
            }
            XposedBridge.log(TAG + "tree -> " + path + " (" + sb.length() + " chars)");
        } catch (Throwable t) {
            XposedBridge.log(TAG + "dump failed: " + t);
        }
    }

    private static String writeFile(java.io.File f, String content) throws java.io.IOException {
        java.io.FileWriter w = new java.io.FileWriter(f, false);
        try {
            w.write(content);
        } finally {
            w.close();
        }
        return f.getAbsolutePath();
    }

    private static void dumpView(View v, int depth, StringBuilder sb) {
        if (v == null || depth > 40) {
            return;
        }
        for (int i = 0; i < depth; i++) {
            sb.append("  ");
        }
        int id = v.getId();
        sb.append(v.getClass().getSimpleName());
        sb.append(" id=").append(id == View.NO_ID ? "-" : CleanConfig.nameOf(v.getResources(), id));
        sb.append(" vis=").append(v.getVisibility());
        sb.append(" shown=").append(v.isShown() ? 1 : 0);
        try {
            int[] loc = new int[2];
            v.getLocationOnScreen(loc);
            sb.append(" box=").append(loc[0]).append(',').append(loc[1]).append(',')
                    .append(v.getWidth()).append('x').append(v.getHeight());
        } catch (Throwable ignored) {
        }
        if (v instanceof android.widget.TextView) {
            CharSequence t = ((android.widget.TextView) v).getText();
            if (t != null && t.length() > 0) {
                sb.append(" text=").append(t.length() > 20 ? t.subSequence(0, 20) : t);
            }
        }
        sb.append('\n');
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            int n = g.getChildCount();
            for (int i = 0; i < n; i++) {
                dumpView(g.getChildAt(i), depth + 1, sb);
            }
        }
    }
}
