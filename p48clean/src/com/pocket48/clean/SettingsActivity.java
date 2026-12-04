package com.pocket48.clean;

import android.app.Activity;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 设置界面：全部用系统控件代码构建，不依赖 AndroidX */
public class SettingsActivity extends Activity {

    private final Set<String> enabled = new LinkedHashSet<String>();
    private final Map<String, Switch> switches = new LinkedHashMap<String, Switch>();
    private Switch master;
    private boolean suppress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        enabled.addAll(CleanConfig.load(this));

        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(20);
        root.setPadding(pad, dp(28), pad, dp(40));
        scroll.addView(root);
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText("口袋48 · 极简观看");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("按控件 id 精确隐藏直播间的杂乱元素，改完重新进入直播间生效。");
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        sub.setAlpha(0.65f);
        sub.setPadding(0, dp(8), 0, dp(18));
        root.addView(sub);

        addSection(root, "快捷方式");
        master = addRow(root, "一键极简（推荐）", "只留视频、聊天、输入框和右上角关闭按钮",
                enabled.containsAll(presetList()) && enabled.size() == CleanConfig.PRESET.length, new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        if (suppress) {
                            return;
                        }
                        enabled.clear();
                        if (isChecked) {
                            enabled.addAll(presetList());
                        }
                        saveAndRefresh();
                    }
                });

        addSection(root, "细项开关");
        for (String[] g : CleanConfig.GROUPS) {
            final String key = g[0];
            Switch sw = addRow(root, g[1], g[2], enabled.contains(key),
                    new CompoundButton.OnCheckedChangeListener() {
                        @Override
                        public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                            if (suppress) {
                                return;
                            }
                            if (isChecked) {
                                enabled.add(key);
                            } else {
                                enabled.remove(key);
                            }
                            saveAndRefresh();
                        }
                    });
            switches.put(key, sw);
        }

        addSection(root, "说明");
        TextView note = new TextView(this);
        note.setText("· 只影响直播观看页（com.pocket.snh48.live.ui.play.*），其他页面不受影响。\n"
                + "· 隐藏「输入框」后将无法发言；隐藏「整条底栏」会连带隐藏消息与礼物入口。\n"
                + "· 若装有其他口袋48 模块（如 com.pocket48.hook），同一控件两边都改可能互相覆盖，建议只留一个。\n"
                + "· 本模块不含任何自动操作，只做界面裁剪。");
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        note.setAlpha(0.7f);
        note.setLineSpacing(dp(4), 1f);
        root.addView(note);

        TextView build = new TextView(this);
        build.setText("target: 口袋48 7.1.44 (26092001)");
        build.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        build.setAlpha(0.4f);
        build.setPadding(0, dp(24), 0, 0);
        root.addView(build);
    }

    private List<String> presetList() {
        List<String> l = new ArrayList<String>();
        for (String s : CleanConfig.PRESET) {
            l.add(s);
        }
        return l;
    }

    private void saveAndRefresh() {
        CleanConfig.save(this, enabled);
        suppress = true;
        for (Map.Entry<String, Switch> e : switches.entrySet()) {
            e.getValue().setChecked(enabled.contains(e.getKey()));
        }
        master.setChecked(enabled.size() == CleanConfig.PRESET.length && enabled.containsAll(presetList()));
        suppress = false;
    }

    private void addSection(LinearLayout root, String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tv.setAlpha(0.55f);
        tv.setPadding(0, dp(22), 0, dp(6));
        root.addView(tv);
    }

    private Switch addRow(LinearLayout root, String title, String desc, boolean checked,
                          CompoundButton.OnCheckedChangeListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(12), 0, dp(12));

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textsLp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        texts.setLayoutParams(textsLp);

        TextView t = new TextView(this);
        t.setText(title);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        texts.addView(t);

        TextView d = new TextView(this);
        d.setText(desc);
        d.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        d.setAlpha(0.6f);
        d.setPadding(0, dp(4), dp(12), 0);
        texts.addView(d);

        row.addView(texts);

        Switch sw = new Switch(this);
        sw.setChecked(checked);
        sw.setOnCheckedChangeListener(listener);
        row.addView(sw);

        root.addView(row);
        return sw;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
