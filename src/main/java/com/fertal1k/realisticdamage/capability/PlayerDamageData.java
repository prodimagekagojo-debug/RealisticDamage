package com.fertal1k.realisticdamage.capability;

public class PlayerDamageData {

    private int bleedingLevel = 0;
    private boolean legBroken = false;
    private boolean armBroken = false;
    private boolean headDamaged = false;
    private int bleedTimer = 0;

    public int getBleedingLevel() { return bleedingLevel; }
    public void setBleedingLevel(int level) { this.bleedingLevel = Math.max(0, Math.min(100, level)); }

    public boolean isLegBroken() { return legBroken; }
    public void setLegBroken(boolean broken) { this.legBroken = broken; }

    public boolean isArmBroken() { return armBroken; }
    public void setArmBroken(boolean broken) { this.armBroken = broken; }

    public boolean isHeadDamaged() { return headDamaged; }
    public void setHeadDamaged(boolean damaged) { this.headDamaged = damaged; }

    public int getBleedTimer() { return bleedTimer; }
    public void setBleedTimer(int timer) { this.bleedTimer = timer; }

    public void reset() {
        bleedingLevel = 0;
        legBroken = false;
        armBroken = false;
        headDamaged = false;
        bleedTimer = 0;
    }
}
