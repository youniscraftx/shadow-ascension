package com.ascension.shadow.client;

import com.ascension.shadow.HunterData;
import com.ascension.shadow.Network;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/** Last data sent by the server. Holds no client-only classes. */
public final class ClientHunter {
    public static volatile HunterData data = HunterData.DEFAULT;
    public static volatile Network.CombatPayload combat =
            new Network.CombatPayload(100, 100, 0, 0, 0, 0, 0);
    public static final Queue<Network.PopupPayload> popups = new ConcurrentLinkedQueue<>();

    private ClientHunter() {}

    public static void popup(Network.PopupPayload payload) {
        if (popups.size() < 6) popups.add(payload);
    }
}
