package com.magicsweetshop.model;

public class Shop {
    private int level;
    private int gold;
    private int maxSlots;
    private int maxOrders;

    public Shop() {
        this.level = 1;
        this.gold = 100;
        this.maxSlots = 6;
        this.maxOrders = 3;
    }

    public int getLevel() {
        return level;
    }

    public int getGold() {
        return gold;
    }

    public void addGold(int amount) {
        this.gold += amount;
    }

    public boolean spendGold(int amount) {
        if (this.gold >= amount) {
            this.gold -= amount;
            return true;
        }
        return false;
    }

    public int getMaxSlots() {
        return maxSlots;
    }

    public int getMaxOrders() {
        return maxOrders;
    }

    public int getUpgradeCost() {
        return level * 500;
    }

    public boolean upgrade() {
        int cost = getUpgradeCost();
        if (gold >= cost) {
            gold -= cost;
            level++;
            maxSlots += 2;
            maxOrders += 1;
            return true;
        }
        return false;
    }
}
