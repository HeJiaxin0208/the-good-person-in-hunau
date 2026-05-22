package com.gamecode.no2;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class BookShelfGame extends JFrame {

    //根据游戏模式动态调整书籍大小
    private int bookSize;
    private int slotWidth;
    private int slotHeight;

    //游戏模式配置
    private GameMode gameMode;
    private int gridSize;
    private int slotCapacity;


    private GameController gameController;
    private JPanel gameGrid;
    private JButton skillButton;
    private JButton returnBookButton; //  新增：还书按钮
    private JLabel skillCooldownLabel;
    private JLabel scoreLabel;
    private JLabel bookStatsLabel;
    private JLabel borrowedBooksLabel; //  新增：显示借书数量
    private JLabel timerLabel; // 计时器标签
    private BookSlotUI[][] slotUIs;
    private javax.swing.Timer skillCooldownTimer;

    //还书模式状态
    private boolean returnBookMode = false;

    //计时器相关
    private javax.swing.Timer gameTimer;
    private int remainingTime; // 剩余时间（秒）
    private boolean gameEnded = false; // 游戏是否结束

    //主窗口引用
    private com.gamecode.main.MainGameWindow mainWindow;

    public BookShelfGame(GameMode mode) {
        this(mode, null);
    }

    public BookShelfGame(GameMode mode, com.gamecode.main.MainGameWindow mainWindow) {
        this.gameMode = mode;
        this.mainWindow = mainWindow;
        this.gridSize = mode.getGridSize();
        this.slotCapacity = 3; //固定为3本书容量
        this.remainingTime = mode.getTimeLimit(); //初始化倒计时

        //根据模式调整尺寸
        if (mode == GameMode.EASY) {
            this.bookSize = 64;      //简单模式书更大
            this.slotWidth = 220;
            this.slotHeight = 80;
        } else {
            this.bookSize = 45;      //困难模式书更小
            this.slotWidth = 160;    // 更小的槽位
            this.slotHeight = 60;
        }

        gameController = new GameController(mode);
        slotUIs = new BookSlotUI[gridSize][gridSize];

        initializeUI();
        gameController.initializeGame();
        updateDisplay();
        startGameTimer(); // 启动计时器
    }

    private void initializeUI() {
        String modeText = gameMode == GameMode.EASY ? "简单模式" : "困难模式";
        setTitle("书架消除游戏 - " + modeText);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(240, 240, 240));

        //创建游戏区域
        gameGrid = createGameGrid();
        add(gameGrid, BorderLayout.CENTER);

        //创建右侧控制面板
        JPanel rightPanel = createRightPanel();
        add(rightPanel, BorderLayout.EAST);

        //创建顶部信息面板
        JPanel topPanel = createTopPanel();
        add(topPanel, BorderLayout.NORTH);

        pack();
        setLocationRelativeTo(null);
        setResizable(false);
    }

    private JPanel createGameGrid() {
        JPanel grid = new JPanel(new GridLayout(gridSize, gridSize, 10, 10));
        grid.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        grid.setBackground(new Color(240, 240, 240));

        for (int row = 0; row < gridSize; row++) {
            for (int col = 0; col < gridSize; col++) {
                BookSlotUI slotUI = new BookSlotUI(row, col, this, gameController, gameMode, bookSize, slotWidth, slotHeight);
                slotUIs[row][col] = slotUI;
                grid.add(slotUI);
            }
        }

        return grid;
    }

    private JPanel createRightPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(240, 240, 240));
        panel.setPreferredSize(new Dimension(200, 0));

        String modeText = gameMode == GameMode.EASY ? "简单模式 (3×3)" : "困难模式 (5×5)";
        JLabel titleLabel = new JLabel("控制面板");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel modeLabel = new JLabel(modeText);
        modeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        modeLabel.setForeground(new Color(102, 102, 102));
        modeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        skillButton = new JButton("借书技能");
        skillButton.setPreferredSize(new Dimension(160, 40));
        skillButton.setMaximumSize(new Dimension(160, 40));
        skillButton.setFont(new Font("微软雅黑", Font.BOLD, 12));
        skillButton.setBackground(new Color(76, 175, 80));
        skillButton.setForeground(Color.WHITE);
        skillButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        skillButton.setFocusPainted(false);
        skillButton.addActionListener(e -> useSkill());

        skillCooldownLabel = new JLabel(" ");
        skillCooldownLabel.setFont(new Font("微软雅黑", Font.PLAIN, 10));
        skillCooldownLabel.setForeground(Color.RED);
        skillCooldownLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        returnBookButton = new JButton("还书");
        returnBookButton.setPreferredSize(new Dimension(160, 40));
        returnBookButton.setMaximumSize(new Dimension(160, 40));
        returnBookButton.setFont(new Font("微软雅黑", Font.BOLD, 12));
        returnBookButton.setBackground(new Color(255, 152, 0));
        returnBookButton.setForeground(Color.WHITE);
        returnBookButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        returnBookButton.setFocusPainted(false);
        returnBookButton.setEnabled(false);
        returnBookButton.addActionListener(e -> toggleReturnBookMode());

        borrowedBooksLabel = new JLabel("借书: 0本");
        borrowedBooksLabel.setFont(new Font("微软雅黑", Font.PLAIN, 10));
        borrowedBooksLabel.setForeground(new Color(255, 152, 0));
        borrowedBooksLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton resetButton = new JButton("重新开始");
        resetButton.setPreferredSize(new Dimension(160, 40));
        resetButton.setMaximumSize(new Dimension(160, 40));
        resetButton.setFont(new Font("微软雅黑", Font.BOLD, 12));
        resetButton.setBackground(new Color(33, 150, 243));
        resetButton.setForeground(Color.WHITE);
        resetButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        resetButton.setFocusPainted(false);
        resetButton.addActionListener(e -> resetGame());

        JButton switchModeButton = new JButton("返回主菜单");
        switchModeButton.setPreferredSize(new Dimension(160, 40));
        switchModeButton.setMaximumSize(new Dimension(160, 40));
        switchModeButton.setFont(new Font("微软雅黑", Font.BOLD, 12));
        switchModeButton.setBackground(new Color(156, 39, 176));
        switchModeButton.setForeground(Color.WHITE);
        switchModeButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        switchModeButton.setFocusPainted(false);
        switchModeButton.addActionListener(e -> returnToMainMenu());

        String rulesText = gameMode == GameMode.EASY ?
                "游戏规则:\n1. 拖拽书籍到任意位置\n2. 三本同色书可消除\n3. 借书技能可移除孤立书籍\n4. 点击还书按钮可主动还书\n5. 借书/还书时会暂停计时\n6. 清空所有书籍即可获胜\n7. 限时3分钟，提前完成有时间奖励\n\n简单模式: 3×3格子, 5种颜色" :
                "游戏规则:\n1. 拖拽书籍到任意位置\n2. 三本同色书可消除\n3. 借书技能可移除孤立书籍\n4. 点击还书按钮可主动还书\n5. 借书/还书时会暂停计时\n6. 清空所有书籍即可获胜\n7. 限时5分钟，提前完成有时间奖励\n\n困难模式: 5×5格子, 9种颜色";

        JTextArea rulesArea = new JTextArea();
        rulesArea.setText(rulesText);
        rulesArea.setFont(new Font("微软雅黑", Font.PLAIN, 9));
        rulesArea.setBackground(new Color(240, 240, 240));
        rulesArea.setForeground(new Color(102, 102, 102));
        rulesArea.setEditable(false);
        rulesArea.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(modeLabel);
        panel.add(Box.createVerticalStrut(15));
        panel.add(skillButton);
        panel.add(Box.createVerticalStrut(3));
        panel.add(skillCooldownLabel);
        panel.add(Box.createVerticalStrut(8));
        panel.add(returnBookButton);
        panel.add(Box.createVerticalStrut(3));
        panel.add(borrowedBooksLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(resetButton);
        panel.add(Box.createVerticalStrut(8));
        panel.add(switchModeButton);
        panel.add(Box.createVerticalStrut(15));
        panel.add(rulesArea);

        return panel;
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        panel.setBackground(new Color(240, 240, 240));

        scoreLabel = new JLabel("分数: 0");
        scoreLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));

        bookStatsLabel = new JLabel("书籍: 0/0");
        bookStatsLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        bookStatsLabel.setForeground(new Color(33, 150, 243));

        timerLabel = new JLabel("剩余时间: " + formatTime(remainingTime));
        timerLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        timerLabel.setForeground(new Color(220, 50, 47));

        JLabel instructionLabel = new JLabel("拖拽书籍到任意位置，三本同色书籍可消除！点击借书/还书有惊喜哦~");
        instructionLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        instructionLabel.setForeground(new Color(102, 102, 102));

        panel.add(scoreLabel);
        panel.add(bookStatsLabel);
        panel.add(timerLabel);
        panel.add(instructionLabel);
        return panel;
    }

    private void toggleReturnBookMode() {
        if (!gameController.canReturnBook()) {
            return;
        }

        if (!returnBookMode) {
            showReturnBookDialog();
        } else {
            returnBookMode = false;
            returnBookButton.setText("还书");
            returnBookButton.setBackground(new Color(255, 152, 0));

            for (int i = 0; i < gridSize; i++) {
                for (int j = 0; j < gridSize; j++) {
                    slotUIs[i][j].setReturnBookMode(false);
                }
            }
        }
    }

    private void actuallyToggleReturnBookMode() {
        returnBookMode = !returnBookMode;

        if (returnBookMode) {
            returnBookButton.setText("取消还书");
            returnBookButton.setBackground(new Color(244, 67, 54));

            JOptionPane.showMessageDialog(this,
                    "还书模式已激活！\n请点击任意有空位的格子来放置书籍。\n点击'取消还书'按钮退出还书模式。",
                    "还书模式",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            returnBookButton.setText("还书");
            returnBookButton.setBackground(new Color(255, 152, 0));
        }

        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                slotUIs[i][j].setReturnBookMode(returnBookMode);
            }
        }
    }

    public void handleReturnBook(int row, int col) {
        if (returnBookMode && gameController.canReturnBookTo(row, col)) {
            if (gameController.returnBook(row, col)) {
                updateDisplay();

                if (!gameController.canReturnBook()) {
                    returnBookMode = false;
                    returnBookButton.setText("还书");
                    returnBookButton.setBackground(new Color(255, 152, 0));
                    returnBookButton.setEnabled(false);

                    for (int i = 0; i < gridSize; i++) {
                        for (int j = 0; j < gridSize; j++) {
                            slotUIs[i][j].setReturnBookMode(false);
                        }
                    }
                }
            }
        }
    }

    private void startGameTimer() {
        gameTimer = new javax.swing.Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!gameEnded) {
                    remainingTime--;
                    timerLabel.setText("剩余时间: " + formatTime(remainingTime));

                    if (remainingTime <= 30) {
                        timerLabel.setForeground(Color.RED);
                        if (remainingTime <= 10) {
                            timerLabel.setVisible(remainingTime % 2 == 0);
                        }
                    } else if (remainingTime <= 60) {
                        timerLabel.setForeground(new Color(255, 140, 0));
                    }

                    if (remainingTime <= 0) {
                        gameTimer.stop();
                        gameEnded = true;
                        showGameOverDialog();
                    }
                }
            }
        });
        gameTimer.start();
    }

    private String formatTime(int seconds) {
        int minutes = seconds / 60;
        int secs = seconds % 60;
        return String.format("%d:%02d", minutes, secs);
    }

    private void stopGameTimer() {
        if (gameTimer != null && gameTimer.isRunning()) {
            gameTimer.stop();
        }
    }

    private void pauseGameTimer() {
        if (gameTimer != null && gameTimer.isRunning()) {
            gameTimer.stop();
        }
    }

    private void resumeGameTimer() {
        if (!gameEnded && gameTimer != null && !gameTimer.isRunning()) {
            gameTimer.start();
        }
    }

    private void returnToMainMenu() {
        stopGameTimer();

        com.gamecode.common.bgm.getInstance().playBGM(com.gamecode.common.bgm.MAIN_MENU_BGM);//恢复主页面BGM

        dispose();
        if (mainWindow != null) {
            mainWindow.setVisible(true);
        } else {
            new com.gamecode.main.DifficultySelection().setVisible(true);
        }
    }

    private void useSkill() {
        if (gameController.canUseSkill() && !gameEnded) {
            showBorrowBookDialog();
        }
    }

    private void showBorrowBookDialog() {
        pauseGameTimer();

        JDialog dialog = new JDialog(this, "借书", true);
        dialog.setLayout(new BorderLayout());
        dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(255, 248, 220));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel imagePanel = new JPanel(new BorderLayout());
        imagePanel.setBackground(new Color(255, 248, 220));
        imagePanel.setPreferredSize(new Dimension(150, 200));

        try {
            //加载图片
            java.net.URL imageURL = getClass().getResource("classmate");
            if (imageURL == null) {
                //如果无扩展名失败，就尝试有.jpg扩展名的路径
                imageURL = getClass().getResource("classmate.jpg");
            }

            if (imageURL != null) {
                ImageIcon girlIcon = new ImageIcon(imageURL);

                //调整图片大小
                Image img = girlIcon.getImage();
                Image scaledImg = img.getScaledInstance(120, 150, Image.SCALE_SMOOTH);
                girlIcon = new ImageIcon(scaledImg);

                JLabel imageLabel = new JLabel(girlIcon);
                imageLabel.setHorizontalAlignment(JLabel.CENTER);
                imagePanel.add(imageLabel, BorderLayout.CENTER);
            } else {
                JLabel errorLabel = new JLabel("图片未找到");
                errorLabel.setHorizontalAlignment(JLabel.CENTER);
                imagePanel.add(errorLabel, BorderLayout.CENTER);
            }
        } catch (Exception e) {
            JLabel errorLabel = new JLabel("图片加载失败");
            errorLabel.setHorizontalAlignment(JLabel.CENTER);
            imagePanel.add(errorLabel, BorderLayout.CENTER);
        }

        JPanel dialogPanel = new JPanel();
        dialogPanel.setLayout(new BoxLayout(dialogPanel, BoxLayout.Y_AXIS));
        dialogPanel.setBackground(new Color(255, 248, 220));
        dialogPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel speechBubble = createSpeechBubble("我想借本书");
        dialogPanel.add(speechBubble);
        dialogPanel.add(Box.createVerticalStrut(20));

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(new Color(255, 248, 220));

        JButton confirmButton = new JButton("好的，借书吧！");
        confirmButton.setFont(new Font("微软雅黑", Font.BOLD, 12));
        confirmButton.setBackground(new Color(76, 175, 80));
        confirmButton.setForeground(Color.WHITE);
        confirmButton.setFocusPainted(false);
        confirmButton.addActionListener(e -> {
            dialog.dispose();
            gameController.useSkill();
            updateDisplay();
            startSkillCooldown();
            resumeGameTimer();
        });

        JButton cancelButton = new JButton("取消");
        cancelButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        cancelButton.setBackground(new Color(158, 158, 158));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setFocusPainted(false);
        cancelButton.addActionListener(e -> {
            dialog.dispose();
            resumeGameTimer();
        });

        buttonPanel.add(confirmButton);
        buttonPanel.add(Box.createHorizontalStrut(10));
        buttonPanel.add(cancelButton);
        dialogPanel.add(buttonPanel);

        mainPanel.add(imagePanel, BorderLayout.WEST);
        mainPanel.add(dialogPanel, BorderLayout.CENTER);

        dialog.add(mainPanel);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void showReturnBookDialog() {
        pauseGameTimer();

        JDialog dialog = new JDialog(this, "还书", true);
        dialog.setLayout(new BorderLayout());
        dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(255,248,220));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel imagePanel = new JPanel(new BorderLayout());
        imagePanel.setBackground(new Color(255,248,220));
        imagePanel.setPreferredSize(new Dimension(150, 200));

        try {
            //尝试加载图片
            ImageIcon girlIcon = null;

            //用相对路径
            try {
                java.net.URL imageURL = getClass().getResource("classmate.jpg");
                if (imageURL != null) {
                    girlIcon = new ImageIcon(imageURL);
                }
            } catch (Exception e1) {
                //静默处理异常
            }

            //如果前面的失败了就尝试绝对路径
            if (girlIcon == null || girlIcon.getIconWidth() <= 0) {
                try {
                    girlIcon = new ImageIcon("D:\\Java\\课设\\课设代码\\src\\com\\gamecode\\no2\\classmate.jpg");
                } catch (Exception e2) {
                    //静默处理异常
                }
            }

            //检查最终结果
            if (girlIcon != null && girlIcon.getIconWidth() > 0) {
                Image img = girlIcon.getImage();
                Image scaledImg = img.getScaledInstance(120, 150, Image.SCALE_SMOOTH);
                girlIcon = new ImageIcon(scaledImg);

                JLabel imageLabel = new JLabel(girlIcon);
                imageLabel.setHorizontalAlignment(JLabel.CENTER);
                imagePanel.add(imageLabel, BorderLayout.CENTER);
            } else {
                JLabel errorLabel = new JLabel("<html><center>图片加载失败</center></html>");
                errorLabel.setHorizontalAlignment(JLabel.CENTER);
                errorLabel.setForeground(Color.RED);
                imagePanel.add(errorLabel, BorderLayout.CENTER);
            }

        } catch (Exception e) {
            JLabel errorLabel = new JLabel("<html><center>图片加载异常</center></html>");
            errorLabel.setHorizontalAlignment(JLabel.CENTER);
            errorLabel.setForeground(Color.RED);
            imagePanel.add(errorLabel, BorderLayout.CENTER);
        }

        JPanel dialogPanel = new JPanel();
        dialogPanel.setLayout(new BoxLayout(dialogPanel, BoxLayout.Y_AXIS));
        dialogPanel.setBackground(new Color(255,248,220));
        dialogPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel speechBubble = createSpeechBubble("我来还书啦！");
        dialogPanel.add(speechBubble);
        dialogPanel.add(Box.createVerticalStrut(20));

        int borrowedCount = gameController.getBorrowedBooksCount();
        JLabel infoLabel = new JLabel("当前借了 " + borrowedCount + " 本书");
        infoLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        infoLabel.setForeground(new Color(102, 102, 102));
        infoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        dialogPanel.add(infoLabel);
        dialogPanel.add(Box.createVerticalStrut(15));

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(new Color(255,248,220));

        JButton confirmButton = new JButton("开始还书");
        confirmButton.setFont(new Font("微软雅黑", Font.BOLD, 12));
        confirmButton.setBackground(new Color(255, 152, 0));
        confirmButton.setForeground(Color.WHITE);
        confirmButton.setFocusPainted(false);
        confirmButton.addActionListener(e -> {
            dialog.dispose();
            actuallyToggleReturnBookMode();
            resumeGameTimer();
        });

        JButton cancelButton = new JButton("取消");
        cancelButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        cancelButton.setBackground(new Color(158, 158, 158));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setFocusPainted(false);
        cancelButton.addActionListener(e -> {
            dialog.dispose();
            resumeGameTimer();
        });

        buttonPanel.add(confirmButton);
        buttonPanel.add(Box.createHorizontalStrut(10));
        buttonPanel.add(cancelButton);
        dialogPanel.add(buttonPanel);

        mainPanel.add(imagePanel, BorderLayout.WEST);
        mainPanel.add(dialogPanel, BorderLayout.CENTER);

        dialog.add(mainPanel);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private JPanel createSpeechBubble(String text) {
        JPanel bubble = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth() - 20, getHeight() - 10, 20, 20);

                g2d.setColor(new Color(200, 200, 200));
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(0, 0, getWidth() - 20, getHeight() - 10, 20, 20);

                int[] xPoints = {20, 30, 40};
                int[] yPoints = {getHeight() - 10, getHeight(), getHeight() - 10};
                g2d.setColor(Color.WHITE);
                g2d.fillPolygon(xPoints, yPoints, 3);
                g2d.setColor(new Color(200, 200, 200));
                g2d.drawPolygon(xPoints, yPoints, 3);

                g2d.dispose();
            }
        };

        bubble.setLayout(new BorderLayout());
        bubble.setOpaque(false);
        bubble.setBorder(BorderFactory.createEmptyBorder(15, 20, 20, 30));

        JLabel textLabel = new JLabel("<html><div style='text-align: center;'>" + text + "</div></html>");
        textLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        textLabel.setHorizontalAlignment(JLabel.CENTER);
        bubble.add(textLabel, BorderLayout.CENTER);

        return bubble;
    }

    private void startSkillCooldown() {
        skillButton.setEnabled(false);
        skillButton.setBackground(Color.GRAY);
        final int[] countdown = {10};

        if (skillCooldownTimer != null && skillCooldownTimer.isRunning()) {
            skillCooldownTimer.stop();
        }

        skillCooldownTimer = new javax.swing.Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                countdown[0]--;
                skillCooldownLabel.setText("冷却时间: " + countdown[0] + " 秒");

                if (countdown[0] <= 0) {
                    skillButton.setEnabled(true);
                    skillButton.setBackground(new Color(76, 175, 80));
                    skillCooldownLabel.setText(" ");
                    skillCooldownTimer.stop();
                    gameController.resetSkillCooldown();
                }
            }
        });
        skillCooldownTimer.start();
    }

    private void resetGame() {
        gameEnded = false;
        returnBookMode = false;
        remainingTime = gameMode.getTimeLimit();
        timerLabel.setText("剩余时间: " + formatTime(remainingTime));
        timerLabel.setForeground(new Color(220, 50, 47));
        timerLabel.setVisible(true);

        gameController.initializeGame();
        updateDisplay();
        skillButton.setEnabled(true);
        skillButton.setBackground(new Color(76, 175, 80));
        skillCooldownLabel.setText(" ");

        returnBookButton.setText("还书");
        returnBookButton.setBackground(new Color(255, 152, 0));
        returnBookButton.setEnabled(false);

        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                slotUIs[i][j].setReturnBookMode(false);
            }
        }

        if (skillCooldownTimer != null && skillCooldownTimer.isRunning()) {
            skillCooldownTimer.stop();
        }

        stopGameTimer();
        startGameTimer();
    }

    private void updateDisplay() {
        scoreLabel.setText("分数: " + gameController.getScore());
        bookStatsLabel.setText("书籍: " + gameController.getTotalEliminatedBooks() + "/" + gameController.getTotalBooksCount());

        int borrowedCount = gameController.getBorrowedBooksCount();
        borrowedBooksLabel.setText("借书: " + borrowedCount + "本");
        returnBookButton.setEnabled(borrowedCount > 0 && !gameEnded);

        for (int row = 0; row < gridSize; row++) {
            for (int col = 0; col < gridSize; col++) {
                slotUIs[row][col].updateBooks(gameController.getSlot(row, col));
            }
        }

        if (gameController.isGameWon() && !gameEnded) {
            gameEnded = true;
            stopGameTimer();
            int timeBonus = remainingTime * 10;
            gameController.addTimeBonus(timeBonus);
            if (mainWindow != null) {
                mainWindow.onLevelCompleted(1);
            }
            showVictoryDialog();
        }
    }

    public void refreshDisplay() {
        if (!gameEnded) {
            updateDisplay();
        }
    }

    private void showGameOverDialog() {
        com.gamecode.common.bgm.getInstance().playDefeat();//播放失败音效

        SwingUtilities.invokeLater(() -> {
            JDialog dialog = new JDialog(this, "游戏结束", true);
            dialog.setLayout(new BorderLayout());

            JPanel content = new JPanel();
            content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
            content.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
            content.setBackground(new Color(255, 240, 240));

            JLabel gameOverLabel = new JLabel("时间到！");
            gameOverLabel.setFont(new Font("微软雅黑", Font.BOLD, 28));
            gameOverLabel.setForeground(new Color(220, 50, 47));
            gameOverLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel failLabel = new JLabel("很遗憾，您没有在规定时间内完成游戏");
            failLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
            failLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel scoreText = new JLabel("最终分数: " + gameController.getScore());
            scoreText.setFont(new Font("微软雅黑", Font.BOLD, 20));
            scoreText.setForeground(new Color(102, 102, 102));
            scoreText.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel statsText = new JLabel("消除书籍: " + gameController.getTotalEliminatedBooks() + "/" + gameController.getTotalBooksCount());
            statsText.setFont(new Font("微软雅黑", Font.PLAIN, 14));
            statsText.setForeground(new Color(102, 102, 102));
            statsText.setAlignmentX(Component.CENTER_ALIGNMENT);

            JPanel buttonPanel = new JPanel(new FlowLayout());
            buttonPanel.setBackground(new Color(255, 240, 240));

            JButton retryButton = new JButton("重新开始");
            retryButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
            retryButton.setPreferredSize(new Dimension(100, 35));
            retryButton.addActionListener(e -> {
                dialog.dispose();
                resetGame();
            });

            JButton closeButton = new JButton("关闭");
            closeButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
            closeButton.setPreferredSize(new Dimension(100, 35));
            closeButton.addActionListener(e -> dialog.dispose());

            buttonPanel.add(retryButton);
            buttonPanel.add(closeButton);

            content.add(gameOverLabel);
            content.add(Box.createVerticalStrut(15));
            content.add(failLabel);
            content.add(Box.createVerticalStrut(20));
            content.add(scoreText);
            content.add(Box.createVerticalStrut(10));
            content.add(statsText);
            content.add(Box.createVerticalStrut(25));
            content.add(buttonPanel);

            dialog.add(content, BorderLayout.CENTER);
            dialog.pack();
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);
        });
    }

    private void showVictoryDialog() {
        com.gamecode.common.bgm.getInstance().playVictory();//播放胜利音效

        SwingUtilities.invokeLater(() -> {
            JDialog dialog = new JDialog(this, "游戏完成", true);
            dialog.setLayout(new BorderLayout());

            JPanel content = new JPanel();
            content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
            content.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
            content.setBackground(new Color(255, 248, 220));

            JLabel congratsLabel = new JLabel("恭喜您！");
            congratsLabel.setFont(new Font("微软雅黑", Font.BOLD, 28));
            congratsLabel.setForeground(new Color(255, 140, 0));
            congratsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            String modeText = gameMode == GameMode.EASY ? "简单模式" : "困难模式";
            JLabel successLabel = new JLabel("成功完成" + modeText + "！");
            successLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
            successLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel scoreText = new JLabel("最终分数: " + gameController.getScore());
            scoreText.setFont(new Font("微软雅黑", Font.BOLD, 20));
            scoreText.setForeground(new Color(34, 139, 34));
            scoreText.setAlignmentX(Component.CENTER_ALIGNMENT);

            int timeBonus = remainingTime * 10;
            JLabel timeBonusText = new JLabel("时间奖励: " + timeBonus + " 分 (剩余" + formatTime(remainingTime) + ")");
            timeBonusText.setFont(new Font("微软雅黑", Font.BOLD, 16));
            timeBonusText.setForeground(new Color(76, 175, 80));
            timeBonusText.setAlignmentX(Component.CENTER_ALIGNMENT);

            JPanel buttonPanel = new JPanel(new FlowLayout());
            buttonPanel.setBackground(new Color(255, 248, 220));

            JButton continueButton = new JButton("继续冒险");
            continueButton.setFont(new Font("微软雅黑", Font.BOLD, 14));
            continueButton.setPreferredSize(new Dimension(120, 35));
            continueButton.setBackground(new Color(76, 175, 80));
            continueButton.setForeground(Color.WHITE);
            continueButton.setFocusPainted(false);
            continueButton.addActionListener(e -> {
                dialog.dispose();
                dispose();
                if (mainWindow != null) {
                    com.gamecode.common.bgm.getInstance().playBGM(com.gamecode.common.bgm.MAIN_MENU_BGM);//播放主页面BGM
                    mainWindow.setVisible(true);
                }
            });

            JButton closeButton = new JButton("关闭");
            closeButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
            closeButton.setPreferredSize(new Dimension(80, 35));
            closeButton.addActionListener(e -> dialog.dispose());

            buttonPanel.add(continueButton);
            buttonPanel.add(closeButton);

            content.add(congratsLabel);
            content.add(Box.createVerticalStrut(15));
            content.add(successLabel);
            content.add(Box.createVerticalStrut(20));
            content.add(scoreText);
            content.add(Box.createVerticalStrut(10));
            content.add(timeBonusText);
            content.add(Box.createVerticalStrut(25));
            content.add(buttonPanel);

            dialog.add(content, BorderLayout.CENTER);
            dialog.pack();
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new BookShelfGame(GameMode.EASY).setVisible(true);
        });
    }
}