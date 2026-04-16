package top.boluofan.musictv.util;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.graphics.drawable.DrawableCompat;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.HashMap;

import top.boluofan.musictv.R;
import top.boluofan.musictv.api.LxRetrofitClient;

public class ThemeHelper {

    private static final Set<Activity> sActivities = new HashSet<>();
    private static int sAccentColor = 0xFF3B82F6;
    private static int[] sBackgroundColors = {0xFF312E81, 0xFF1E1B4B, 0xFF0F172A};

    // key -> themed drawable cache
    private static final Map<String, Drawable> sThemedDrawables = new HashMap<>();

    // ──────────────────────────── 生命周期 ────────────────────────────

    public static void onActivityCreated(Activity activity) {
        sActivities.add(activity);
        applyTheme(activity);
    }

    public static void onActivityResumed(Activity activity) {
        applyTheme(activity);
    }

    public static void onActivityDestroyed(Activity activity) {
        sActivities.remove(activity);
    }

    public static void setThemeColor(android.content.Context context, int color) {
        sAccentColor = color;
        sBackgroundColors = ThemeManager.getBackgroundColors(context);
        LxRetrofitClient.setThemeColor(context, color);
        rebuildThemedDrawables();
        refreshAllActivities();
    }

    public static int getAccentColor() {
        return sAccentColor;
    }

    public static void loadFromPrefs(android.content.Context context) {
        sAccentColor = LxRetrofitClient.getThemeColor(context);
        sBackgroundColors = ThemeManager.getBackgroundColors(context);
    }

    private static void refreshAllActivities() {
        for (Activity a : sActivities) {
            if (a != null && !a.isFinishing()) {
                applyTheme(a);
            }
        }
    }

    // ──────────────────────────── 重建所有主题 drawable ────────────────────────────

    private static void rebuildThemedDrawables() {
        sThemedDrawables.clear();
        sThemedDrawables.put("bg_app_gradient", buildAppGradientBg());
        sThemedDrawables.put("selector_item_bg", buildSelectorItemBg());
        sThemedDrawables.put("bg_btn_primary", buildBtnPrimaryBg());
        sThemedDrawables.put("btn_focused_circle", buildFocusedCircleBg());
        sThemedDrawables.put("bg_thumb_focused", buildThumbFocusedBg());
        sThemedDrawables.put("bg_tab_selected", buildTabSelectedBg());
        sThemedDrawables.put("selector_source_item", buildSourceItemBg());
        sThemedDrawables.put("selector_ranking_board", buildRankingBoardBg());
    }

    // bg_app_gradient: 应用背景三色渐变，每个主题有专属配色
    private static Drawable buildAppGradientBg() {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setOrientation(GradientDrawable.Orientation.TOP_BOTTOM);
        gd.setColors(sBackgroundColors);
        gd.setGradientType(GradientDrawable.LINEAR_GRADIENT);
        return gd;
    }

    // selector_item_bg:
    //   state_focused: shadow(#30FFFFFF) + accent fill + white stroke
    //   default: transparent
    private static Drawable buildSelectorItemBg() {
        StateListDrawable sld = new StateListDrawable();

        GradientDrawable shadow = new GradientDrawable();
        shadow.setShape(GradientDrawable.RECTANGLE);
        shadow.setCornerRadius(dp(12));
        shadow.setColor(Color.argb(48, 255, 255, 255));

        GradientDrawable accent = new GradientDrawable();
        accent.setShape(GradientDrawable.RECTANGLE);
        accent.setCornerRadius(dp(10));
        accent.setColor(sAccentColor);
        accent.setStroke(dp(2), Color.WHITE);

        LayerDrawable focusedLayer = new LayerDrawable(new Drawable[]{shadow, accent});
        focusedLayer.setLayerInset(1, 0, dp(1), 0, dp(-1));
        sld.addState(new int[]{android.R.attr.state_focused}, focusedLayer);

        GradientDrawable def = new GradientDrawable();
        def.setShape(GradientDrawable.RECTANGLE);
        def.setCornerRadius(dp(10));
        def.setColor(Color.TRANSPARENT);
        sld.addState(new int[]{}, def);

        return sld;
    }

    // bg_btn_primary: 纯主题色圆角矩形
    private static Drawable buildBtnPrimaryBg() {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setCornerRadius(dp(8));
        gd.setColor(sAccentColor);
        return gd;
    }

    // btn_focused_circle: 圆形主题色
    private static Drawable buildFocusedCircleBg() {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.OVAL);
        gd.setColor(sAccentColor);
        return gd;
    }

    // bg_thumb_focused: 主题色描边矩形
    private static Drawable buildThumbFocusedBg() {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setCornerRadius(dp(4));
        gd.setStroke(dp(2), sAccentColor);
        return gd;
    }

    // bg_tab_selected: 主题色填充矩形
    private static Drawable buildTabSelectedBg() {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setCornerRadius(dp(6));
        gd.setColor(sAccentColor);
        return gd;
    }

    // selector_source_item:
    //   state_selected: 50% alpha accent
    //   state_focused: shadow + accent fill + white stroke
    //   state_pressed: 25% alpha white
    //   default: transparent
    private static Drawable buildSourceItemBg() {
        StateListDrawable sld = new StateListDrawable();

        GradientDrawable sel = new GradientDrawable();
        sel.setShape(GradientDrawable.RECTANGLE);
        sel.setCornerRadius(dp(4));
        int accentR = Color.red(sAccentColor);
        int accentG = Color.green(sAccentColor);
        int accentB = Color.blue(sAccentColor);
        sel.setColor(Color.argb(128, accentR, accentG, accentB));
        sld.addState(new int[]{android.R.attr.state_selected}, sel);

        GradientDrawable shadow = new GradientDrawable();
        shadow.setShape(GradientDrawable.RECTANGLE);
        shadow.setColor(Color.argb(48, 255, 255, 255));

        GradientDrawable acc = new GradientDrawable();
        acc.setShape(GradientDrawable.RECTANGLE);
        acc.setCornerRadius(dp(4));
        acc.setColor(sAccentColor);
        acc.setStroke(dp(2), Color.WHITE);

        LayerDrawable focusedLayer = new LayerDrawable(new Drawable[]{shadow, acc});
        focusedLayer.setLayerInset(1, dp(2), dp(2), dp(2), dp(2));
        sld.addState(new int[]{android.R.attr.state_focused}, focusedLayer);

        GradientDrawable press = new GradientDrawable();
        press.setShape(GradientDrawable.RECTANGLE);
        press.setCornerRadius(dp(4));
        press.setColor(Color.argb(64, 255, 255, 255));
        sld.addState(new int[]{android.R.attr.state_pressed}, press);

        GradientDrawable def = new GradientDrawable();
        def.setShape(GradientDrawable.RECTANGLE);
        def.setCornerRadius(dp(4));
        def.setColor(Color.TRANSPARENT);
        sld.addState(new int[]{}, def);

        return sld;
    }

    // selector_ranking_board:
    //   state_selected/focused: accent fill + white stroke
    //   default: transparent
    private static Drawable buildRankingBoardBg() {
        StateListDrawable sld = new StateListDrawable();

        GradientDrawable accentStroke = new GradientDrawable();
        accentStroke.setShape(GradientDrawable.RECTANGLE);
        accentStroke.setCornerRadius(dp(8));
        accentStroke.setColor(sAccentColor);
        accentStroke.setStroke(dp(2), Color.WHITE);

        sld.addState(new int[]{android.R.attr.state_selected}, accentStroke);
        sld.addState(new int[]{android.R.attr.state_focused}, accentStroke);

        GradientDrawable def = new GradientDrawable();
        def.setShape(GradientDrawable.RECTANGLE);
        def.setCornerRadius(dp(8));
        def.setColor(Color.TRANSPARENT);
        sld.addState(new int[]{}, def);

        return sld;
    }

    // ──────────────────────────── 应用主题到视图树 ────────────────────────────

    public static void applyTheme(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        if (sThemedDrawables.isEmpty()) rebuildThemedDrawables();
        applyToViewTree(activity.getWindow().getDecorView());
    }

    private static void applyToViewTree(View view) {
        if (view == null) return;
        replaceBackgroundDrawable(view);
        tintImageViewIcon(view);
        applyAccentTextColor(view);
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                applyToViewTree(vg.getChildAt(i));
            }
        }
    }

    private static void replaceBackgroundDrawable(View view) {
        Drawable bg = view.getBackground();
        if (bg == null) return;

        String key = findMatchingThemedKey(bg);
        // 优先用 tag 记录已应用的主题 key，替换时不再依赖 drawable 特征匹配
        if (key == null) {
            Object tag = view.getTag(R.id.tag_theme_key);
            if (tag instanceof String) key = (String) tag;
        }
        if (key != null && sThemedDrawables.containsKey(key)) {
            Drawable themed = sThemedDrawables.get(key).mutate();
            view.setBackground(themed);
            view.setTag(R.id.tag_theme_key, key);
        }
    }

    // 通过 drawable 的内部结构特征判断它对应哪个主题 drawable
    private static String findMatchingThemedKey(Drawable d) {
        try {
            if (d instanceof StateListDrawable) {
                return matchStateListDrawable((StateListDrawable) d);
            }
            if (d instanceof LayerDrawable) {
                return matchLayerDrawable((LayerDrawable) d);
            }
            if (d instanceof GradientDrawable) {
                return matchGradientDrawable((GradientDrawable) d);
            }
        } catch (Exception ignored) {}
        return null;
    }

    private static String matchStateListDrawable(StateListDrawable sld) {
        // selector_source_item: 4 states (selected, focused, pressed, default)
        // selector_ranking_board: 3 states (selected/focused, focused, default)
        // selector_item_bg: 2 states (focused, default)
        try {
            java.lang.reflect.Field f = StateListDrawable.class.getDeclaredField("mNumStates");
            f.setAccessible(true);
            int num = f.getInt(sld);
            if (num == 4) return "selector_source_item";
            if (num == 3) return "selector_ranking_board";
            if (num == 2) return "selector_item_bg";
        } catch (Exception ignored) {}
        return null;
    }

    private static String matchLayerDrawable(LayerDrawable layer) {
        int n = layer.getNumberOfLayers();
        if (n == 2) {
            Drawable child0 = layer.getDrawable(0);
            if (child0 instanceof GradientDrawable) {
                int[] c = ((GradientDrawable) child0).getColors();
                if (c != null && c.length == 1 && c[0] == 0x30FFFFFF) {
                    return "selector_item_bg";
                }
            }
        }
        return null;
    }

    private static String matchGradientDrawable(GradientDrawable gd) {
        int[] colors = gd.getColors();
        if (colors == null) return null;

        if (colors.length == 3) {
            // bg_app_gradient: 三色渐变背景，endColor 固定为 #0F172A
            if (colors[2] == 0xFF0F172A) {
                return "bg_app_gradient";
            }
        }

        if (colors.length == 1) {
            int c = colors[0];
            float rx = gd.getCornerRadius();
            if (c == sAccentColor) {
                if (gd.getShape() == GradientDrawable.OVAL) return "btn_focused_circle";
                if (rx >= dp(6)) return "bg_tab_selected";
                return "bg_btn_primary";
            }
        }
        return null;
    }

    private static void tintImageViewIcon(View view) {
        if (!(view instanceof ImageView)) return;
        ImageView iv = (ImageView) view;
        Drawable d = iv.getDrawable();
        if (d == null) return;
        d = d.mutate();
        Drawable wrapped = DrawableCompat.wrap(d);
        DrawableCompat.setTint(wrapped, sAccentColor);
        iv.setImageDrawable(wrapped);
    }

    private static void applyAccentTextColor(View view) {
        if (!(view instanceof TextView)) return;
        TextView tv = (TextView) view;
        int color = tv.getCurrentTextColor();
        // 原硬编码蓝色/亮蓝色文字 -> 主题色
        if (color == 0xFF3B82F6 || color == 0xFF26A2FF) {
            tv.setTextColor(sAccentColor);
        }
    }

    private static int dp(int dp) {
        return (int) (dp * 1);
    }
}
