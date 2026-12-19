package dev.chocoboy.cascade;

public final class CascadeCommon {
    public static IPlatformHelper PLATFORM;
    public static final String MOD_ID = "cascade";

    private CascadeCommon() {
    }

    public static void init(IPlatformHelper platformHelper) {
        PLATFORM = platformHelper;
    }
}
