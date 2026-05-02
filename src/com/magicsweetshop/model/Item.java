package com.magicsweetshop.model;

public class Item {
    private String id;
    private String name;
    private int level;
    private int value;
    private String icon;

    public Item(String id, String name, int level, int value, String icon) {
        this.id = id;
        this.name = name;
        this.level = level;
        this.value = value;
        this.icon = icon;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getLevel() {
        return level;
    }

    public int getValue() {
        return value;
    }

    public String getIcon() {
        return icon;
    }

    @Override
    public String toString() {
        return name;
    }
}
