package cn.edu.sicnu.cs.heyanjun.myapplication8;

/**
 * 天气类型文本 -> 图标 drawable 资源的映射工具。
 * 匹配顺序：雷 > 雪 > 雨 > 晴 > 阴 > 云，避免"雷阵雨"被误判为雨。
 */
public final class WeatherIconUtil {

    private WeatherIconUtil() {
    }

    public static int getIconResId(String type) {
        if (type == null) {
            return R.drawable.cloud;
        }
        String t = type.trim();
        if (t.contains("雷")) {
            return R.drawable.thunder;
        }
        if (t.contains("雪")) {
            return R.drawable.snow;
        }
        if (t.contains("雨")) {
            return R.drawable.rain;
        }
        if (t.contains("晴")) {
            return R.drawable.sun;
        }
        if (t.contains("阴")) {
            return R.drawable.mcloud;
        }
        if (t.contains("云")) {
            return R.drawable.cloud;
        }
        return R.drawable.cloud;
    }
}
