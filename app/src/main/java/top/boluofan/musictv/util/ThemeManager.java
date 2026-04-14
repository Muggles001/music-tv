package top.boluofan.musictv.util;

import android.content.Context;
import android.graphics.Color;
import top.boluofan.musictv.api.LxRetrofitClient;

public class ThemeManager {

    public static final int THEME_BLUE = 0;
    public static final int THEME_CYAN = 1;
    public static final int THEME_PURPLE = 2;
    public static final int THEME_PINK = 3;
    public static final int THEME_GREEN = 4;
    public static final int THEME_ORANGE = 5;

    // 背景渐变三色（start=顶部, center=中部, end=底部）
    // start/center 为主色调的暗调，end 统一固定深色
    private static final int[] BG_START = {
            0xFF312E81,  // 默认蓝 - 深靛蓝
            0xFF0D4F5C,  // 清新青 - 深青
            0xFF3D2E6B,  // 高贵紫 - 深紫
            0xFF4A1942,  // 可爱粉 - 深玫红
            0xFF0F3D2E,  // 生机绿 - 深墨绿
            0xFF4A2810,  // 活力橙 - 深赭棕
    };

    private static final int[] BG_CENTER = {
            0xFF1E1B4B,  // 默认蓝 - 暗蓝紫
            0xFF0A2D3A,  // 清新青 - 暗青
            0xFF1E1B4B,  // 高贵紫 - 暗蓝紫（同默认）
            0xFF2D0F29,  // 可爱粉 - 暗玫红
            0xFF0A2920,  // 生机绿 - 暗墨绿
            0xFF2D1A0A,  // 活力橙 - 暗赭棕
    };

    private static final int BG_END = 0xFF0F172A; // 统一深底色

    public static final ThemePreset[] PRESETS = {
            new ThemePreset(THEME_BLUE, "默认蓝",   0xFF3B82F6),
            new ThemePreset(THEME_CYAN, "清新青",   0xFF06B6D4),
            new ThemePreset(THEME_PURPLE, "高贵紫", 0xFF8B5CF6),
            new ThemePreset(THEME_PINK, "可爱粉",   0xFFEC4899),
            new ThemePreset(THEME_GREEN, "生机绿",  0xFF10B981),
            new ThemePreset(THEME_ORANGE, "活力橙", 0xFFF97316),
    };

    public static int getCurrentThemeIndex(Context context) {
        int color = LxRetrofitClient.getThemeColor(context);
        for (int i = 0; i < PRESETS.length; i++) {
            if (PRESETS[i].color == color) return i;
        }
        return THEME_BLUE;
    }

    public static int getAccentColor(Context context) {
        return LxRetrofitClient.getThemeColor(context);
    }

    public static int[] getBackgroundColors(Context context) {
        int index = getCurrentThemeIndex(context);
        return new int[]{BG_START[index], BG_CENTER[index], BG_END};
    }

    public static class ThemePreset {
        public final int index;
        public final String name;
        public final int color;

        public ThemePreset(int index, String name, int color) {
            this.index = index;
            this.name = name;
            this.color = color;
        }
    }
}
