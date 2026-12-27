package net.smartinfrastructure.blockentity;

/** Block entity that can be upgraded with Upgrade Cards (absolute tier 1..5). */
public interface Upgradeable {
    int upgradeTier();

    void setUpgradeTier(int tier);
}
