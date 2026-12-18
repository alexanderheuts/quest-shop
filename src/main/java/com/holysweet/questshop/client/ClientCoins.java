package com.holysweet.questshop.client;

public final class ClientCoins {
    public static final int TEXT_COLOR = 0xFFD966;

    private static int BALANCE = 0;
    private static boolean isTeam;

    private ClientCoins() {}

    public static void set(int value, boolean team) {
        BALANCE = Math.max(0, value);
        isTeam = team;
    }

    public static void clear() {
        BALANCE = 0;
        isTeam = false;
    }

    public static int get() { return BALANCE; }

    public static boolean isTeam() { return isTeam; }
}
