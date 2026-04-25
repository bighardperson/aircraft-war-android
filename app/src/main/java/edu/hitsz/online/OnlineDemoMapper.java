package edu.hitsz.online;

public final class OnlineDemoMapper {
    private OnlineDemoMapper() {
    }

    public static int scoreForRemotePilot(int id, String pilotName, String region, String squad) {
        int safeId = Math.max(1, id);
        int base = 5600 + safeId * 321;
        base += safeLength(pilotName) * 37;
        base += safeLength(region) * 19;
        base += safeLength(squad) * 13;
        return base;
    }

    public static String modeForRemotePilot(int id) {
        int bucket = Math.abs(id) % 3;
        if (bucket == 0) {
            return "简单模式";
        }
        if (bucket == 1) {
            return "普通模式";
        }
        return "困难模式";
    }

    public static String latencyLabel(long latencyMs) {
        if (latencyMs <= 0) {
            return "未知";
        }
        if (latencyMs < 250) {
            return "优秀";
        }
        if (latencyMs < 600) {
            return "稳定";
        }
        if (latencyMs < 1200) {
            return "偏慢";
        }
        return "较差";
    }

    private static int safeLength(String text) {
        return text == null ? 0 : text.trim().length();
    }
}
