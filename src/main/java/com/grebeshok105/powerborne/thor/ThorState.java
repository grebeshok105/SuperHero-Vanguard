package com.grebeshok105.powerborne.thor;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

public final class ThorState {
    private final Map<ThorAbility, Integer> cooldowns = new EnumMap<>(ThorAbility.class);
    private int lightningCharge = ThorConstants.MAX_CHARGE;
    private ThorAbility selectedAbility = ThorAbility.THROW_MJOLNIR;
    private UUID mjolnirUuid;
    private boolean flightEnabled;
    private int godModeTicks;

    public int lightningCharge() {
        return lightningCharge;
    }

    public void setLightningCharge(int lightningCharge) {
        this.lightningCharge = Math.max(0, Math.min(ThorConstants.MAX_CHARGE, lightningCharge));
    }

    public boolean spendCharge(int amount) {
        if (lightningCharge < amount) {
            return false;
        }
        lightningCharge -= amount;
        return true;
    }

    public ThorAbility selectedAbility() {
        return selectedAbility;
    }

    public void setSelectedAbility(ThorAbility selectedAbility) {
        this.selectedAbility = selectedAbility;
    }

    public UUID mjolnirUuid() {
        return mjolnirUuid;
    }

    public void setMjolnir(UUID mjolnirUuid) {
        this.mjolnirUuid = mjolnirUuid;
    }

    public void clearMjolnir() {
        this.mjolnirUuid = null;
    }

    public boolean flightEnabled() {
        return flightEnabled;
    }

    public void setFlightEnabled(boolean flightEnabled) {
        this.flightEnabled = flightEnabled;
    }

    public int godModeTicks() {
        return godModeTicks;
    }

    public void setGodModeTicks(int godModeTicks) {
        this.godModeTicks = Math.max(0, godModeTicks);
    }

    public void tick() {
        if (lightningCharge < ThorConstants.MAX_CHARGE) {
            lightningCharge++;
        }
        if (godModeTicks > 0) {
            godModeTicks--;
            if (lightningCharge > 0 && godModeTicks % 10 == 0) {
                lightningCharge--;
            }
        }
        cooldowns.replaceAll((ability, ticks) -> Math.max(0, ticks - 1));
    }

    public int cooldown(ThorAbility ability) {
        return cooldowns.getOrDefault(ability, 0);
    }

    public boolean isReady(ThorAbility ability) {
        return cooldown(ability) <= 0;
    }

    public void setCooldown(ThorAbility ability, int ticks) {
        cooldowns.put(ability, Math.max(0, ticks));
    }
}
