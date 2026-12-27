package net.smartinfrastructure.blockentity;

import java.util.HashMap;
import java.util.Map;

/** In-memory wireless energy channels: channel -> FE per tick currently available. */
public final class WirelessEnergyState {
    private static final Map<Integer, Integer> CHANNELS = new HashMap<>();

    private WirelessEnergyState() { }

    public static void setChannel(int channel, int rate) {
        if (rate <= 0) CHANNELS.remove(channel);
        else CHANNELS.put(channel, Math.max(0, rate));
    }

    public static int getChannel(int channel) {
        return CHANNELS.getOrDefault(channel, 0);
    }
}
