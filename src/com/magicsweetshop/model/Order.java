package com.magicsweetshop.model;

public class Order {
    private String customerName;
    private Item requestedItem;
    private int reward;
    private boolean completed;

    public Order(String customerName, Item requestedItem, int reward) {
        this.customerName = customerName;
        this.requestedItem = requestedItem;
        this.reward = reward;
        this.completed = false;
    }

    public String getCustomerName() {
        return customerName;
    }

    public Item getRequestedItem() {
        return requestedItem;
    }

    public int getReward() {
        return reward;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    @Override
    public String toString() {
        return customerName + " 需要 " + requestedItem.getName() + " (奖励: " + reward + "金币)";
    }
}
