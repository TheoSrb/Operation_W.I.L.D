package net.tiew.operationWild.gui;

import net.tiew.operationWild.networking.packets.to_client.RitualSyncPacket;

public final class ClientRitualState {

    private ClientRitualState() {}

    public static boolean active = false;
    public static int phase = 0;
    public static int wave = 0;
    public static int totalWaves = 0;
    public static int remaining = 0;

    public static void update(RitualSyncPacket packet) {
        active = packet.active();
        phase = packet.phase();
        wave = packet.wave();
        totalWaves = packet.totalWaves();
        remaining = packet.remaining();
    }

    public static void reset() {
        active = false;
        phase = 0;
        wave = 0;
        totalWaves = 0;
        remaining = 0;
    }
}
