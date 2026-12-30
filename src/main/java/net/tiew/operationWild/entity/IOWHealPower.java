package net.tiew.operationWild.entity;

public interface IOWHealPower {

    float HEAL_POWER_REFERENCE = 1.0f;

    float getHealPower();

    float getHealPowerCap();

    boolean upgradeHealPower();
}
