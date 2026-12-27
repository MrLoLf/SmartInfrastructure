package net.smartinfrastructure.blockentity;

import java.util.HashMap;
import java.util.Map;

/**
 * Wireless channel state. In-memory for v1 (per server instance): transmitters repopulate
 * channels within one tick after a restart. Upgrade to PersistentState in v1.1 if needed.
 */
public final class WirelessNetworkState {
    private static final Map<Integer, Integer> CHANNELS = new HashMap<>();

    private WirelessNetworkState() { }

    public static void setChannel(int channel, int signal) {
        if (signal <= 0) CHANNELS.remove(channel);
        else CHANNELS.put(channel, Math.max(0, Math.min(15, signal)));
    }

    public static int getChannel(int channel) {
        return CHANNELS.getOrDefault(channel, 0);
    }
}
