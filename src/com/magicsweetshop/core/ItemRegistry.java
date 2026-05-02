package com.magicsweetshop.core;

import com.magicsweetshop.model.Item;
import java.util.HashMap;
import java.util.Map;

public class ItemRegistry {
    private static Map<String, Item> items = new HashMap<>();
    private static Map<String, String> recipes = new HashMap<>();

    static {
        // 初始化基础食材 (Level 1)
        registerItem(new Item("egg", "鸡蛋", 1, 5, "🥚"));
        registerItem(new Item("milk", "牛奶", 1, 5, "🥛"));
        registerItem(new Item("flour", "面粉", 1, 5, "🌾"));
        registerItem(new Item("sugar", "糖", 1, 5, "🍬"));
        registerItem(new Item("berry", "浆果", 1, 8, "🍓"));
        registerItem(new Item("chocolate", "巧克力", 1, 10, "🍫"));

        // 中级甜品 (Level 2)
        registerItem(new Item("dough", "面团", 2, 15, "🥖"));
        registerItem(new Item("cream", "奶油", 2, 15, "🍦"));
        registerItem(new Item("jam", "果酱", 2, 18, "🫙"));

        // 高级甜品 (Level 3)
        registerItem(new Item("cupcake", "纸杯蛋糕", 3, 40, "🧁"));
        registerItem(new Item("cookie", "饼干", 3, 35, "🍪"));
        registerItem(new Item("icecream", "冰淇淋", 3, 45, "🍨"));

        // 顶级甜品 (Level 4)
        registerItem(new Item("cake", "蛋糕", 4, 100, "🎂"));
        registerItem(new Item("weddingcake", "婚礼蛋糕", 4, 150, "💍"));

        // 合成配方
        // 鸡蛋 + 鸡蛋 = 面团
        registerRecipe("egg", "egg", "dough");
        // 牛奶 + 牛奶 = 奶油
        registerRecipe("milk", "milk", "cream");
        // 浆果 + 浆果 = 果酱
        registerRecipe("berry", "berry", "jam");
        // 面粉 + 面粉 = 面团
        registerRecipe("flour", "flour", "dough");
        // 糖 + 糖 = 奶油
        registerRecipe("sugar", "sugar", "cream");
        // 巧克力 + 巧克力 = 饼干
        registerRecipe("chocolate", "chocolate", "cookie");

        // 中级合成
        // 面团 + 面团 = 纸杯蛋糕
        registerRecipe("dough", "dough", "cupcake");
        // 奶油 + 奶油 = 冰淇淋
        registerRecipe("cream", "cream", "icecream");
        // 果酱 + 果酱 = 饼干
        registerRecipe("jam", "jam", "cookie");

        // 高级合成
        // 纸杯蛋糕 + 纸杯蛋糕 = 蛋糕
        registerRecipe("cupcake", "cupcake", "cake");
        // 饼干 + 饼干 = 婚礼蛋糕
        registerRecipe("cookie", "cookie", "weddingcake");
        // 冰淇淋 + 冰淇淋 = 蛋糕
        registerRecipe("icecream", "icecream", "cake");

        // 顶级合成
        // 蛋糕 + 蛋糕 = 婚礼蛋糕
        registerRecipe("cake", "cake", "weddingcake");
    }

    private static void registerItem(Item item) {
        items.put(item.getId(), item);
    }

    private static void registerRecipe(String item1, String item2, String result) {
        recipes.put(item1 + "_" + item2, result);
        recipes.put(item2 + "_" + item1, result);
    }

    public static Item getItem(String id) {
        return items.get(id);
    }

    public static Item getRandomBasicItem() {
        String[] basics = {"egg", "milk", "flour", "sugar", "berry", "chocolate"};
        int index = (int) (Math.random() * basics.length);
        return getItem(basics[index]);
    }

    public static Item getRandomOrderItem(int shopLevel) {
        int maxLevel = Math.min(shopLevel + 1, 4);
        int level = (int) (Math.random() * maxLevel) + 1;
        
        if (level == 1) {
            String[] basics = {"egg", "milk", "flour", "sugar", "berry", "chocolate"};
            return getItem(basics[(int) (Math.random() * basics.length)]);
        } else if (level == 2) {
            String[] mids = {"dough", "cream", "jam"};
            return getItem(mids[(int) (Math.random() * mids.length)]);
        } else if (level == 3) {
            String[] highs = {"cupcake", "cookie", "icecream"};
            return getItem(highs[(int) (Math.random() * highs.length)]);
        } else {
            String[] tops = {"cake", "weddingcake"};
            return getItem(tops[(int) (Math.random() * tops.length)]);
        }
    }

    public static Item merge(Item item1, Item item2) {
        if (item1 == null || item2 == null) return null;
        if (!item1.getId().equals(item2.getId())) return null;

        String recipeKey = item1.getId() + "_" + item2.getId();
        String resultId = recipes.get(recipeKey);
        
        if (resultId != null) {
            return getItem(resultId);
        }
        return null;
    }
}
