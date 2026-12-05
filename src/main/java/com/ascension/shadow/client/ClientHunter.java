package com.ascension.shadow.client;

import com.ascension.shadow.HunterData;
import com.ascension.shadow.Network;

/** Last copy of the local player's data sent by the server. Holds no client-only classes. */
public final class ClientHunter {
    public static volatile HunterData data = HunterData.DEFAULT;

    public static volatile Network.CombatPayload combat =
            new Network.CombatPayload(100, 100, 0, 0, 0, 0);

    private ClientHunter() {}
}
