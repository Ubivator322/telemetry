class Trends {

    // 20 трендов, они всегда одинаковые
    public static String[] names = {
            "trend_1",
            "trend_2",
            "trend_3",
            "trend_4",
            "trend_5",
            "trend_6",
            "trend_7",
            "trend_8",
            "trend_9",
            "trend_10",
            "trend_11",
            "trend_12",
            "trend_13",
            "trend_14",
            "trend_15",
            "trend_16",
            "trend_17",
            "trend_18",
            "trend_19",
            "trend_20"
    };

    public static boolean isTrend(String name) {
        for (int i = 0; i < names.length; i++) {
            if (names[i].equals(name)) {
                return true;
            }
        }
        return false;
    }
}
