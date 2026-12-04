package com.holysweet.questshop.client;

public final class ClientCoins {
    private static int BALANCE = 0;
    private static boolean isTeam;

    private ClientCoins() {}

    public static void set(int value, boolean team) {
        BALANCE = Math.max(0, value);
        isTeam = team;
    }

    public static int get() { return BALANCE; }

    public static boolean isTeam() { return isTeam; }
}
