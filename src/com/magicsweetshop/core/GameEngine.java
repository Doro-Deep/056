package com.magicsweetshop.core;

import com.magicsweetshop.model.*;
import java.util.ArrayList;
import java.util.List;

public class GameEngine {
    private Shop shop;
    private List<Item> inventory;
    private List<Order> orders;
    private String[] customerNames = {
        "小明", "小红", "小李", "小王", "小张", "小刘", "小陈", "小林",
        "魔法师", "精灵", "矮人", "骑士", "公主", "国王", "王后", "龙宝宝"
    };

    public GameEngine() {
        this.shop = new Shop();
        this.inventory = new ArrayList<>();
        this.orders = new ArrayList<>();
        initializeInventory();
        generateInitialOrders();
    }

    private void initializeInventory() {
        for (int i = 0; i < 4; i++) {
            inventory.add(ItemRegistry.getRandomBasicItem());
        }
    }

    private void generateInitialOrders() {
        for (int i = 0; i < shop.getMaxOrders(); i++) {
            generateNewOrder();
        }
    }

    public void generateNewOrder() {
        if (orders.size() >= shop.getMaxOrders()) {
            return;
        }
        String customerName = customerNames[(int) (Math.random() * customerNames.length)];
        Item requestedItem = ItemRegistry.getRandomOrderItem(shop.getLevel());
        int reward = requestedItem.getValue() * 2 + (int) (Math.random() * 20);
        orders.add(new Order(customerName, requestedItem, reward));
    }

    public boolean canMerge(Item item1, Item item2) {
        if (item1 == null || item2 == null) return false;
        return item1.getId().equals(item2.getId()) && ItemRegistry.merge(item1, item2) != null;
    }

    public boolean mergeItems(int index1, int index2) {
        if (index1 < 0 || index1 >= inventory.size() || 
            index2 < 0 || index2 >= inventory.size() ||
            index1 == index2) {
            return false;
        }

        Item item1 = inventory.get(index1);
        Item item2 = inventory.get(index2);
        
        if (!canMerge(item1, item2)) {
            return false;
        }

        Item result = ItemRegistry.merge(item1, item2);
        if (result == null) {
            return false;
        }

        int minIndex = Math.min(index1, index2);
        int maxIndex = Math.max(index1, index2);
        
        inventory.remove(maxIndex);
        inventory.remove(minIndex);
        inventory.add(result);

        return true;
    }

    public boolean addRandomItem() {
        if (inventory.size() >= shop.getMaxSlots()) {
            return false;
        }
        inventory.add(ItemRegistry.getRandomBasicItem());
        return true;
    }

    public boolean removeItem(int index) {
        if (index < 0 || index >= inventory.size()) {
            return false;
        }
        inventory.remove(index);
        return true;
    }

    public boolean completeOrder(int orderIndex, int itemIndex) {
        if (orderIndex < 0 || orderIndex >= orders.size() ||
            itemIndex < 0 || itemIndex >= inventory.size()) {
            return false;
        }

        Order order = orders.get(orderIndex);
        Item item = inventory.get(itemIndex);

        if (order.isCompleted()) {
            return false;
        }

        if (!item.getId().equals(order.getRequestedItem().getId())) {
            return false;
        }

        order.setCompleted(true);
        shop.addGold(order.getReward());
        inventory.remove(itemIndex);
        orders.remove(orderIndex);
        
        return true;
    }

    public boolean upgradeShop() {
        return shop.upgrade();
    }

    public Shop getShop() {
        return shop;
    }

    public List<Item> getInventory() {
        return new ArrayList<>(inventory);
    }

    public List<Order> getOrders() {
        return new ArrayList<>(orders);
    }

    public Item getItem(int index) {
        if (index < 0 || index >= inventory.size()) {
            return null;
        }
        return inventory.get(index);
    }

    public int getGold() {
        return shop.getGold();
    }

    public int getShopLevel() {
        return shop.getLevel();
    }

    public int getUpgradeCost() {
        return shop.getUpgradeCost();
    }

    public int getMaxSlots() {
        return shop.getMaxSlots();
    }

    public int getMaxOrders() {
        return shop.getMaxOrders();
    }
}
