package com.pocket48.hook;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 「极简观看」配置与「视图 id -> 分组」映射表（原 p48clean 模块，已并入主模块）。
 * id 名来自口袋48 7.1.44 (26092001) 的 res/layout/activity_live_play.xml 及其 include 的子布局，
 * 并且都在真机直播页的视图树 dump 里核对过。
 */
public final class CleanConfig {

    /** 目标应用包名 */
    public static final String PKG = "com.pocket.snh48.activity";
    /** 配置所在 SharedPreferences（与主模块共用 "config"） */
    public static final String PREFS = "config";
    /** 分组集合 key（逗号分隔的组名） */
    public static final String KEY_GROUPS = "clean_groups";
    /** 总开关 key */
    public static final String KEY_ENABLED = "clean_enabled";

    /** 分组 id、标题、说明 */
    public static final String[][] GROUPS = new String[][]{
            {"header_avatar", "头像与昵称", "左上角主播头像和名字（整个头部）"},
            {"header_extra", "头部杂项", "在线人数、礼推数、公告、代言/会员标识"},
            {"rank", "榜单入口", "送礼榜、贡献榜、计分榜"},
            {"event_icon", "活动与商城悬浮", "右侧活动图标列、悬浮购物车、悬浮活动入口"},
            {"gift_fx", "礼物特效", "全屏礼物动画、滑屏礼物、撒花"},
            {"join_notice", "进场与飘屏", "进场动画、通知条、带货/星空飘屏"},
            {"danmaku", "弹幕层", "视频上方滚动弹幕、表情弹幕、弹幕按钮"},
            {"chat_area", "聊天区", "底部聊天消息列表（隐藏后只剩视频画面）"},
            {"bottom_extra", "底栏杂项", "商城、KTV、关系、截图、更多、生成记录、点歌、礼物按钮"},
            {"bottom_all", "整条底栏", "隐藏底部整排按钮"},
            {"more_panel", "更多面板", "屏蔽弹幕/进场/特效的设置面板"},
            {"replay", "回放控件", "播放键、进度条、分享、投屏、收藏"},
            {"pk_ktv", "PK 与 KTV", "PK 布局、游戏榜、KTV 标题与消息"},
            {"panels", "功能浮层", "礼物面板、VIP 列表、购物列表、AI 面板、进度滑条"},
            {"float_widget", "挂件与横幅", "直播间挂件、代言 logo、活动横幅、养成图标"},
            {"close_btn", "关闭按钮", "右上角 X（隐藏后用返回手势退出直播间）"},
            {"danmu_input", "输入框", "聊天/弹幕输入条（隐藏后无法发言）"}
    };

    /** 分组 -> 需要隐藏的 view id 名 */
    private static final Map<String, String[]> IDS = new LinkedHashMap<String, String[]>();

    static {
        IDS.put("header_avatar", new String[]{
                "avatar_layout"
        });
        IDS.put("header_extra", new String[]{
                "header_view", "people_count", "jitui_cout", "tv_agent_creater", "tv_agent_hot",
                "tv_member_support", "level_icon", "btn_announcement", "btn_announcement2",
                "announcement_text", "btn_announcement_edit", "btn_announcement_save", "announcement_count"
        });
        IDS.put("rank", new String[]{
                "user_top_list", "gongxian_layout", "vote_layout"
        });
        IDS.put("event_icon", new String[]{
                "rv_event_icon", "iv_shopping", "iv_float_event"
        });
        IDS.put("gift_fx", new String[]{
                "frame_gift", "live_slide_gift_anim", "fallingView", "simplefallingView", "iv_cloase_falling"
        });
        IDS.put("join_notice", new String[]{
                "join_room_view", "join_room_no_header_view", "join_room_header_view",
                "cl_notify", "daiwang_view", "starwoView"
        });
        IDS.put("danmaku", new String[]{
                "dv_danmuView", "gif_image_view", "btn_danmu"
        });
        IDS.put("chat_area", new String[]{
                "live_barrage_view", "live_play_msg_view", "play_msg_layout"
        });
        IDS.put("bottom_extra", new String[]{
                "bottom_iv_mall", "bottom_iv_ktv", "bottom_iv_relation", "bottom_iv_screenshot",
                "bottom_iv_more", "bottom_iv_gift", "ll_live_ai_art_record", "bottom_ai_art_record",
                "tv_task_total", "choose_song"
        });
        IDS.put("bottom_all", new String[]{
                "bottom_layout"
        });
        IDS.put("more_panel", new String[]{
                "more_setting"
        });
        IDS.put("replay", new String[]{
                "play_button", "current_progress", "play_duation", "offline_share", "offline_danmu",
                "bottom_iv_collect", "bottom_iv_cast", "bottom_play_ai_art_record"
        });
        IDS.put("pk_ktv", new String[]{
                "pk_guest_layout", "game_rank_view", "ktv_show_title", "ktv_msg_view", "pk_result_panel"
        });
        IDS.put("panels", new String[]{
                "vip_function_List", "rcv_shopping", "choose_song_settting",
                "aigift", "aisound", "text_to_pic", "seek_bar", "iv_seek_lable"
        });
        IDS.put("float_widget", new String[]{
                "badge_list", "agent_logo", "circleIndicator",
                "bannerContainer", "bannerViewPager", "bannerTitle", "bannerDefaultImage",
                "chickenContent", "chicken_icon", "count_chicken"
        });
        IDS.put("close_btn", new String[]{
                "btn_close"
        });
        IDS.put("danmu_input", new String[]{
                "danmu_eidt_layout"
        });
    }

    /** 推荐预设：纯视频画面（用返回手势退出直播间） */
    public static final String[] PRESET = new String[]{
            "header_avatar", "header_extra", "rank", "event_icon", "gift_fx", "join_notice",
            "danmaku", "chat_area", "bottom_extra", "replay", "pk_ktv", "panels",
            "float_widget", "close_btn"
    };

    private static volatile Set<String> hiddenIds = Collections.emptySet();
    private static volatile Set<String> enabledGroups = Collections.emptySet();
    private static final Map<Integer, String> NAME_CACHE = new ConcurrentHashMap<Integer, String>();

    /** 没有 id、只能按类名识别的悬浮层（口袋48 的悬浮挂件容器） */
    private static final String FLOAT_MANAGER_CLASS =
            "com.pocket.snh48.lib.widget.floatingx.view.FxManagerView";

    private CleanConfig() {
    }

    public static Set<String> presetSet() {
        return new HashSet<String>(Arrays.asList(PRESET));
    }

    public static boolean isKnownGroup(String group) {
        return IDS.containsKey(group);
    }

    /** 生效：把分组集合展开成需要隐藏的 id 名集合 */
    public static void setEnabled(Set<String> groups) {
        Set<String> ids = new HashSet<String>();
        for (String g : groups) {
            String[] arr = IDS.get(g);
            if (arr != null) {
                Collections.addAll(ids, arr);
            }
        }
        hiddenIds = ids;
        enabledGroups = new HashSet<String>(groups);
        NAME_CACHE.clear();
    }

    public static boolean isGroupEnabled(String group) {
        return enabledGroups.contains(group);
    }

    public static boolean isEmpty() {
        return hiddenIds.isEmpty();
    }

    public static boolean isHiddenName(String name) {
        return name != null && hiddenIds.contains(name);
    }

    public static boolean isHiddenClass(String className) {
        return FLOAT_MANAGER_CLASS.equals(className) && isGroupEnabled("float_widget");
    }

    public static String nameOf(Resources res, int id) {
        String cached = NAME_CACHE.get(id);
        if (cached != null) {
            return cached.isEmpty() ? null : cached;
        }
        String name = "";
        try {
            String full = res.getResourceName(id);
            if (full != null) {
                int i = full.indexOf('/');
                name = i >= 0 ? full.substring(i + 1) : full;
            }
        } catch (Throwable ignored) {
        }
        NAME_CACHE.put(id, name);
        return name.isEmpty() ? null : name;
    }

    public static Set<String> parse(String s) {
        Set<String> out = new HashSet<String>();
        if (s == null || s.isEmpty()) {
            return out;
        }
        for (String part : s.split(",")) {
            String g = part.trim();
            if (isKnownGroup(g)) {
                out.add(g);
            }
        }
        return out;
    }

    public static String serialize(Set<String> groups) {
        List<String> order = new ArrayList<String>();
        for (String[] g : GROUPS) {
            if (groups.contains(g[0])) {
                order.add(g[0]);
            }
        }
        StringBuilder sb = new StringBuilder();
        for (String g : order) {
            if (sb.length() > 0) {
                sb.append(',');
            }
            sb.append(g);
        }
        return sb.toString();
    }

    /** 调试用：当前生效的 id 名列表 */
    public static String debugHidden() {
        List<String> list = new ArrayList<String>(hiddenIds);
        Collections.sort(list);
        StringBuilder sb = new StringBuilder();
        for (String s : list) {
            if (sb.length() > 0) {
                sb.append(',');
            }
            sb.append(s);
        }
        return sb.toString();
    }

    /** 设置界面与 provider 进程使用：读取已保存的分组；首次运行返回推荐预设 */
    public static String loadSerialized(Context ctx) {
        try {
            SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            if (!sp.contains(KEY_GROUPS)) {
                return serialize(presetSet());
            }
            return sp.getString(KEY_GROUPS, "");
        } catch (Throwable t) {
            return serialize(presetSet());
        }
    }

    public static Set<String> load(Context ctx) {
        return parse(loadSerialized(ctx));
    }

    public static void save(Context ctx, Set<String> groups) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sp.edit().putString(KEY_GROUPS, serialize(groups)).apply();
    }

    public static boolean isEnabled(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return sp.getBoolean(KEY_ENABLED, false);
    }

    public static void setEnabledFlag(Context ctx, boolean on) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sp.edit().putBoolean(KEY_ENABLED, on).apply();
    }
}
