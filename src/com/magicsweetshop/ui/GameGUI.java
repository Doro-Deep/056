package com.magicsweetshop.ui;

import com.magicsweetshop.core.GameEngine;
import com.magicsweetshop.core.ItemRegistry;
import com.magicsweetshop.model.Item;
import com.magicsweetshop.model.Order;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class GameGUI extends JFrame {
    private GameEngine engine;
    private JPanel inventoryPanel;
    private JPanel ordersPanel;
    private JLabel goldLabel;
    private JLabel levelLabel;
    private JLabel slotsLabel;
    private JLabel selectedItemLabel;
    private JButton upgradeButton;
    private int selectedIndex = -1;
    private int firstSelectedForMerge = -1;
    private Color selectedColor = new Color(255, 215, 0);
    private Color defaultColor = new Color(255, 248, 220);
    private Color orderMatchColor = new Color(144, 238, 144);
    private Color mergeSelectedColor = new Color(255, 192, 203);

    public GameGUI() {
        engine = new GameEngine();
        initializeUI();
    }

    private void initializeUI() {
        setTitle("魔法甜品合成店");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setLocationRelativeTo(null);
        setResizable(true);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(new Color(255, 250, 240));

        // 顶部状态栏
        JPanel statusPanel = createStatusPanel();
        mainPanel.add(statusPanel, BorderLayout.NORTH);

        // 中央区域
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(new Color(255, 250, 240));

        // 库存区域
        JPanel inventoryWrapper = new JPanel(new BorderLayout(5, 5));
        inventoryWrapper.setBackground(new Color(255, 250, 240));
        
        JLabel inventoryTitle = new JLabel("🍰 甜品工作台", JLabel.CENTER);
        inventoryTitle.setFont(new Font("微软雅黑", Font.BOLD, 18));
        inventoryTitle.setBorder(new EmptyBorder(5, 5, 5, 5));
        inventoryWrapper.add(inventoryTitle, BorderLayout.NORTH);

        inventoryPanel = new JPanel(new GridLayout(2, 4, 10, 10));
        inventoryPanel.setBackground(new Color(255, 250, 240));
        inventoryPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(210, 180, 140), 2, true),
            " 选择两个相同物品进行合成 "
        ));
        inventoryWrapper.add(inventoryPanel, BorderLayout.CENTER);

        selectedItemLabel = new JLabel("选中: 无", JLabel.CENTER);
        selectedItemLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        selectedItemLabel.setBorder(new EmptyBorder(5, 5, 5, 5));
        inventoryWrapper.add(selectedItemLabel, BorderLayout.SOUTH);

        centerPanel.add(inventoryWrapper, BorderLayout.CENTER);

        // 订单区域
        JPanel ordersWrapper = new JPanel(new BorderLayout(5, 5));
        ordersWrapper.setBackground(new Color(255, 250, 240));
        ordersWrapper.setPreferredSize(new Dimension(280, 0));

        JLabel ordersTitle = new JLabel("📋 顾客订单", JLabel.CENTER);
        ordersTitle.setFont(new Font("微软雅黑", Font.BOLD, 18));
        ordersTitle.setBorder(new EmptyBorder(5, 5, 5, 5));
        ordersWrapper.add(ordersTitle, BorderLayout.NORTH);

        ordersPanel = new JPanel();
        ordersPanel.setLayout(new BoxLayout(ordersPanel, BoxLayout.Y_AXIS));
        ordersPanel.setBackground(new Color(255, 250, 240));
        ordersPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(210, 180, 140), 2, true),
            " 点击物品后再点击订单完成 "
        ));
        
        JScrollPane scrollPane = new JScrollPane(ordersPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getViewport().setBackground(new Color(255, 250, 240));
        ordersWrapper.add(scrollPane, BorderLayout.CENTER);

        centerPanel.add(ordersWrapper, BorderLayout.EAST);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // 底部功能按钮
        JPanel buttonPanel = createButtonPanel();
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
        
        refreshUI();
        setVisible(true);
    }

    private JPanel createStatusPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(139, 69, 19));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel titleLabel = new JLabel("✨ 魔法甜品合成店 ✨", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        panel.add(titleLabel, BorderLayout.CENTER);

        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
        statsPanel.setOpaque(false);

        goldLabel = new JLabel("💰 金币: 100");
        goldLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        goldLabel.setForeground(Color.YELLOW);

        levelLabel = new JLabel("⭐ 等级: 1");
        levelLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        levelLabel.setForeground(Color.YELLOW);

        slotsLabel = new JLabel("📦 格子: 4/6");
        slotsLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        slotsLabel.setForeground(Color.YELLOW);

        statsPanel.add(goldLabel);
        statsPanel.add(levelLabel);
        statsPanel.add(slotsLabel);

        panel.add(statsPanel, BorderLayout.EAST);

        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panel.setBackground(new Color(255, 250, 240));

        JButton addButton = createStyledButton("➕ 添加食材", new Color(100, 149, 237));
        addButton.addActionListener(e -> addItem());

        JButton clearSelectionButton = createStyledButton("🔄 清除选择", new Color(255, 165, 0));
        clearSelectionButton.addActionListener(e -> clearSelection());

        upgradeButton = createStyledButton("🏪 升级商店", new Color(255, 105, 180));
        upgradeButton.addActionListener(e -> upgradeShop());

        JButton refreshOrdersButton = createStyledButton("📋 刷新订单", new Color(152, 251, 152));
        refreshOrdersButton.addActionListener(e -> addNewOrders());

        JButton helpButton = createStyledButton("❓ 游戏帮助", new Color(221, 160, 221));
        helpButton.addActionListener(e -> showHelp());

        panel.add(addButton);
        panel.add(clearSelectionButton);
        panel.add(refreshOrdersButton);
        panel.add(upgradeButton);
        panel.add(helpButton);

        return panel;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.BOLD, 14));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setPreferredSize(new Dimension(130, 40));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.darker());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private void refreshUI() {
        refreshInventory();
        refreshOrders();
        refreshStatus();
    }

    private void refreshInventory() {
        inventoryPanel.removeAll();
        List<Item> items = engine.getInventory();
        int maxSlots = engine.getMaxSlots();

        for (int i = 0; i < maxSlots; i++) {
            JPanel slotPanel = new JPanel(new BorderLayout());
            slotPanel.setBorder(BorderFactory.createLineBorder(new Color(210, 180, 140), 2, true));
            slotPanel.setBackground(defaultColor);

            if (i < items.size()) {
                Item item = items.get(i);
                final int index = i;

                JLabel iconLabel = new JLabel(item.getIcon(), JLabel.CENTER);
                iconLabel.setFont(new Font("Dialog", Font.PLAIN, 48));

                JLabel nameLabel = new JLabel(item.getName(), JLabel.CENTER);
                nameLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));

                JLabel levelLabel = new JLabel("Lv." + item.getLevel(), JLabel.CENTER);
                levelLabel.setFont(new Font("微软雅黑", Font.PLAIN, 11));
                levelLabel.setForeground(new Color(100, 100, 100));

                slotPanel.add(iconLabel, BorderLayout.CENTER);
                slotPanel.add(nameLabel, BorderLayout.SOUTH);
                slotPanel.add(levelLabel, BorderLayout.NORTH);

                if (i == firstSelectedForMerge) {
                    slotPanel.setBackground(mergeSelectedColor);
                    slotPanel.setBorder(BorderFactory.createLineBorder(new Color(255, 105, 180), 3, true));
                } else if (i == selectedIndex) {
                    slotPanel.setBackground(selectedColor);
                    slotPanel.setBorder(BorderFactory.createLineBorder(new Color(255, 165, 0), 3, true));
                }

                // 检查是否匹配订单
                if (hasMatchingOrder(item)) {
                    slotPanel.setBorder(BorderFactory.createLineBorder(new Color(50, 205, 50), 3, true));
                }

                slotPanel.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        selectItem(index);
                    }
                });
            } else {
                JLabel emptyLabel = new JLabel("空", JLabel.CENTER);
                emptyLabel.setFont(new Font("微软雅黑", Font.PLAIN, 20));
                emptyLabel.setForeground(Color.LIGHT_GRAY);
                slotPanel.add(emptyLabel, BorderLayout.CENTER);
            }

            slotPanel.setCursor(new Cursor(Cursor.HAND_CURSOR));
            inventoryPanel.add(slotPanel);
        }

        inventoryPanel.revalidate();
        inventoryPanel.repaint();
    }

    private boolean hasMatchingOrder(Item item) {
        List<Order> orders = engine.getOrders();
        for (Order order : orders) {
            if (order.getRequestedItem().getId().equals(item.getId())) {
                return true;
            }
        }
        return false;
    }

    private void refreshOrders() {
        ordersPanel.removeAll();
        List<Order> orders = engine.getOrders();

        if (orders.isEmpty()) {
            JLabel noOrdersLabel = new JLabel("暂无订单", JLabel.CENTER);
            noOrdersLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
            noOrdersLabel.setForeground(Color.GRAY);
            noOrdersLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            ordersPanel.add(Box.createVerticalStrut(20));
            ordersPanel.add(noOrdersLabel);
        } else {
            for (int i = 0; i < orders.size(); i++) {
                Order order = orders.get(i);
                final int orderIndex = i;

                JPanel orderPanel = new JPanel(new BorderLayout());
                orderPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createEmptyBorder(5, 5, 5, 5),
                    BorderFactory.createLineBorder(new Color(210, 180, 140), 2, true)
                ));
                orderPanel.setBackground(new Color(255, 248, 220));

                // 检查是否可以完成这个订单
                boolean canComplete = selectedIndex != -1 && 
                    engine.getItem(selectedIndex) != null &&
                    engine.getItem(selectedIndex).getId().equals(order.getRequestedItem().getId());

                if (canComplete) {
                    orderPanel.setBackground(orderMatchColor);
                    orderPanel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createEmptyBorder(5, 5, 5, 5),
                        BorderFactory.createLineBorder(new Color(50, 205, 50), 3, true)
                    ));
                }

                JPanel topPanel = new JPanel(new BorderLayout());
                topPanel.setOpaque(false);

                JLabel customerLabel = new JLabel("👤 " + order.getCustomerName());
                customerLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));

                JLabel rewardLabel = new JLabel("💰 " + order.getReward() + " 金币");
                rewardLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
                rewardLabel.setForeground(new Color(205, 133, 63));

                topPanel.add(customerLabel, BorderLayout.WEST);
                topPanel.add(rewardLabel, BorderLayout.EAST);

                JPanel itemPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
                itemPanel.setOpaque(false);

                JLabel itemIcon = new JLabel(order.getRequestedItem().getIcon());
                itemIcon.setFont(new Font("Dialog", Font.PLAIN, 32));

                JLabel itemName = new JLabel(order.getRequestedItem().getName());
                itemName.setFont(new Font("微软雅黑", Font.PLAIN, 14));

                itemPanel.add(itemIcon);
                itemPanel.add(itemName);

                orderPanel.add(topPanel, BorderLayout.NORTH);
                orderPanel.add(itemPanel, BorderLayout.CENTER);

                if (canComplete) {
                    JLabel hintLabel = new JLabel("▶ 点击完成订单", JLabel.CENTER);
                    hintLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
                    hintLabel.setForeground(new Color(0, 100, 0));
                    orderPanel.add(hintLabel, BorderLayout.SOUTH);
                }

                orderPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
                orderPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, orderPanel.getPreferredSize().height));
                orderPanel.setCursor(new Cursor(Cursor.HAND_CURSOR));

                orderPanel.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        tryCompleteOrder(orderIndex);
                    }
                });

                ordersPanel.add(orderPanel);
                ordersPanel.add(Box.createVerticalStrut(5));
            }
        }

        ordersPanel.revalidate();
        ordersPanel.repaint();
    }

    private void refreshStatus() {
        goldLabel.setText("💰 金币: " + engine.getGold());
        levelLabel.setText("⭐ 等级: " + engine.getShopLevel());
        slotsLabel.setText("📦 格子: " + engine.getInventory().size() + "/" + engine.getMaxSlots());
        upgradeButton.setText("🏪 升级商店 (" + engine.getUpgradeCost() + "金币)");
    }

    private void selectItem(int index) {
        if (firstSelectedForMerge == -1) {
            firstSelectedForMerge = index;
            selectedIndex = index;
            selectedItemLabel.setText("选中: " + engine.getItem(index).getName() + " (可提交订单 或 再选一个相同物品合成)");
        } else if (firstSelectedForMerge == index) {
            firstSelectedForMerge = -1;
            selectedIndex = index;
            selectedItemLabel.setText("选中: " + engine.getItem(index).getName() + " (用于提交订单)");
        } else {
            Item item1 = engine.getItem(firstSelectedForMerge);
            Item item2 = engine.getItem(index);
            
            if (engine.canMerge(item1, item2)) {
                if (engine.mergeItems(firstSelectedForMerge, index)) {
                    Item result = ItemRegistry.merge(item1, item2);
                    if (result != null) {
                        showMessage("✨ 合成成功！\n" + item1.getIcon() + " + " + item2.getIcon() + " = " + result.getIcon() + " " + result.getName(), "合成成功");
                    }
                }
                clearSelection();
                return;
            } else {
                showMessage("💡 两个物品不同，无法合成\n已切换选择为: " + item2.getName(), "提示");
                firstSelectedForMerge = index;
                selectedIndex = index;
                selectedItemLabel.setText("选中: " + engine.getItem(index).getName() + " (可提交订单 或 再选一个相同物品合成)");
            }
        }
        refreshUI();
    }

    private void clearSelection() {
        firstSelectedForMerge = -1;
        selectedIndex = -1;
        selectedItemLabel.setText("选中: 无");
        refreshUI();
    }

    private void addItem() {
        if (engine.addRandomItem()) {
            refreshUI();
        } else {
            showMessage("❌ 库存已满！请升级商店或使用物品", "添加失败");
        }
    }

    private void tryCompleteOrder(int orderIndex) {
        if (selectedIndex == -1) {
            showMessage("💡 请先点击选中正确的物品，再点击订单完成", "提示");
            return;
        }

        Item selectedItem = engine.getItem(selectedIndex);
        Order order = engine.getOrders().get(orderIndex);

        if (selectedItem.getId().equals(order.getRequestedItem().getId())) {
            int reward = order.getReward();
            String itemName = order.getRequestedItem().getName();
            String customer = order.getCustomerName();

            if (engine.completeOrder(orderIndex, selectedIndex)) {
                showMessage("🎉 订单完成！\n" + customer + " 非常满意你的 " + itemName + "\n获得 " + reward + " 金币！", "订单完成");
                clearSelection();
                // 可能生成新订单
                engine.generateNewOrder();
                refreshUI();
            }
        } else {
            showMessage("❌ 物品不匹配！\n订单需要: " + order.getRequestedItem().getName() + 
                "\n你选中的是: " + selectedItem.getName(), "无法完成订单");
        }
    }

    private void upgradeShop() {
        int cost = engine.getUpgradeCost();
        int currentGold = engine.getGold();

        if (currentGold >= cost) {
            int oldSlots = engine.getMaxSlots();
            int oldOrders = engine.getMaxOrders();
            int newLevel = engine.getShopLevel() + 1;

            if (engine.upgradeShop()) {
                showMessage("🏆 商店升级成功！\n" +
                    "等级: " + engine.getShopLevel() + "\n" +
                    "库存格子: " + oldSlots + " → " + engine.getMaxSlots() + " (+2)\n" +
                    "订单位置: " + oldOrders + " → " + engine.getMaxOrders() + " (+1)\n" +
                    "可解锁更高级甜品订单！", "升级成功");
                refreshUI();
            }
        } else {
            showMessage("❌ 金币不足！\n需要: " + cost + " 金币\n当前: " + currentGold + " 金币", "升级失败");
        }
    }

    private void addNewOrders() {
        List<Order> orders = engine.getOrders();
        if (orders.size() < engine.getMaxOrders()) {
            engine.generateNewOrder();
            refreshUI();
        } else {
            showMessage("💡 订单已满！请先完成当前订单", "提示");
        }
    }

    private void showMessage(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    private void showHelp() {
        String helpText = 
            "🎮 游戏玩法说明：\n\n" +
            "1️⃣ 合成甜品\n" +
            "   - 点击选中第一个物品\n" +
            "   - 再点击另一个相同的物品\n" +
            "   - 两个相同物品会合成更高级的甜品\n\n" +
            "2️⃣ 完成订单\n" +
            "   - 点击选中正确的物品\n" +
            "   - 再点击对应订单完成\n" +
            "   - 获得金币奖励\n\n" +
            "3️⃣ 合成配方\n" +
            "   🥚+🥚=🥖 面团  🥛+🥛=🍦 奶油\n" +
            "   🍓+🍓=🫙 果酱  🍫+🍫=🍪 饼干\n" +
            "   🌾+🌾=🥖 面团  🍬+🍬=🍦 奶油\n" +
            "   🥖+🥖=🧁 纸杯蛋糕  🍦+🍦=🍨 冰淇淋\n" +
            "   🧁+🧁=🎂 蛋糕  🍪+🍪=💍 婚礼蛋糕\n" +
            "   🎂+🎂=💍 婚礼蛋糕\n\n" +
            "4️⃣ 商店升级\n" +
            "   - 用金币升级商店\n" +
            "   - 获得更多库存格子\n" +
            "   - 获得更多订单位置\n" +
            "   - 解锁更高级甜品订单";

        JOptionPane.showMessageDialog(this, helpText, "游戏帮助", JOptionPane.INFORMATION_MESSAGE);
    }
}
