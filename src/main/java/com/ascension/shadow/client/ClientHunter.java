package com.ascension.shadow.client;

import com.ascension.shadow.HunterData;

/** Last copy of the local player's data sent by the server. Holds no client-only classes. */
public final class ClientHunter {
    public static volatile HunterData data = HunterData.DEFAULT;

    private ClientHunter() {}
}
