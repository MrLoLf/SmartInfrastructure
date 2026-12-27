package net.smartinfrastructure;

import java.util.ArrayList;
import java.util.List;

/**
 * Optional energy providers for Wireless Energy Transmitters. Third-party mods
 * (or future native AE2/Mekanism bridges) can register a provider; transmitters
 * drain adjacent Energy Storage first, then registered providers, up to
 * {@link ModConfig#WIRELESS_ENERGY_RATE} FE/t in total.
 */
public final class EnergyBridge {
    @FunctionalInterface
    public interface EnergyProvider {
        /** Drain up to {@code amount} FE from this source; returns amount drained. */
        int drain(int amount);
    }

    private static final List<EnergyProvider> PROVIDERS = new ArrayList<>();

    private EnergyBridge() { }

    public static void register(EnergyProvider provider) {
        if (provider != null) {
            PROVIDERS.add(provider);
        }
    }

    public static int drainFromProviders(int amount) {
        int remaining = amount;
        int drained = 0;
        for (EnergyProvider provider : PROVIDERS) {
            if (remaining <= 0) break;
            int got = Math.max(0, Math.min(remaining, provider.drain(remaining)));
            drained += got;
            remaining -= got;
        }
        return drained;
    }
}
