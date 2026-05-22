package com.gamecode.main;

import com.gamecode.common.bgm;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.net.URL;

/**
 * 主游戏窗口 - 关卡选择界面
 */
public class MainGameWindow extends JFrame {

    public MainGameWindow() {
        initUI();
    }

    private void initUI() {
        setTitle("三好湘农人 - 关卡选择");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // 创建背景面板
        BackgroundPanel backgroundPanel = new BackgroundPanel();
        backgroundPanel.setLayout(null); // 使用绝对布局，可以精确定位按钮

        // 创建关卡按钮 - 根据图片中建筑物位置调整坐标
        JButton level1Button = createLevelButton("第一关\n拼图游戏", 0);
        level1Button.setBounds(155, 140, 120, 80); // 可以根据实际图片调整位置

        JButton level2Button = createLevelButton("第二关\n书架消除", 1);
        level2Button.setBounds(170, 380, 120, 80); // 可以根据实际图片调整位置

        JButton level3Button = createLevelButton("第三关\n数织游戏", 2);
        level3Button.setBounds(450, 270, 120, 80); // 可以根据实际图片调整位置

        // 返回按钮
        JButton backButton = new JButton("返回");
        backButton.setFont(new Font("微软雅黑", Font.BOLD, 16));
        backButton.setBackground(new Color(255, 255, 255, 150));
        backButton.setForeground(Color.BLACK);
        backButton.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        backButton.setFocusPainted(false);
        backButton.setBounds(50, 50, 80, 40);
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                new DifficultySelection().setVisible(true);
            }
        });

        // 添加按钮到面板
        backgroundPanel.add(level1Button);
        backgroundPanel.add(level2Button);
        backgroundPanel.add(level3Button);
        backgroundPanel.add(backButton);

        add(backgroundPanel);

        // 更新按钮状态
        updateButtonStates();
    }

    // 创建关卡按钮
    private JButton createLevelButton(String text, int level) {
        JButton button = new JButton("<html><center>" + text.replace("\n", "<br>") + "</center></html>");
        button.setFont(new Font("微软雅黑", Font.BOLD, 16));

        // 设置按钮样式：透明底、透明边框、黑色字
        button.setBackground(new Color(255, 255, 255, 100)); // 半透明背景
        button.setForeground(Color.BLACK);
        button.setBorder(BorderFactory.createLineBorder(new Color(0, 0, 0, 100), 1)); // 半透明边框
        button.setFocusPainted(false);
        button.setContentAreaFilled(true);
        button.setOpaque(false);

        // 按钮点击事件
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                startLevel(level);
            }
        });

        return button;
    }

    // 启动关卡 - 修改为包含BGM控制
    private void startLevel(int level) {
        GameManager gameManager = GameManager.getInstance();

        // 检查关卡是否解锁
        if (!gameManager.isLevelUnlocked(level)) {
            JOptionPane.showMessageDialog(this,
                    "请先完成第" + level + "关！",
                    "关卡未解锁",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // 停止主页面BGM，播放关卡BGM
        bgm.getInstance().playLevelBGM(level);

        // 隐藏当前窗口
        setVisible(false);

        // 根据关卡启动相应游戏
        switch (level) {
            case 0: // 第一关：拼图游戏
                showPuzzleStoryDialog(); // 先显示情景说明
                break;
            case 1: // 第二关：书架消除
                showBookShelfStoryDialog(); // 先显示情景说明
                break;
            case 2: // 第三关：数织游戏
                startNonogramGame();
                break;
        }
    }

    // 显示第一关情景说明弹窗
    // 在 MainGameWindow.java 中替换 showPuzzleStoryDialog() 方法
    private void showPuzzleStoryDialog() {
        JDialog storyDialog = new JDialog(this, "情景说明", true);
        storyDialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        storyDialog.setLayout(new BorderLayout());
        storyDialog.setSize(750, 550); // 进一步增加宽度和高度
        storyDialog.setLocationRelativeTo(this);

        // 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(240, 248, 255));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 创建带颜色的矩形面板
        JPanel storyPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // 绘制带颜色的矩形背景
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // 创建渐变背景
                GradientPaint gradient = new GradientPaint(
                        0, 0, new Color(255, 240, 245),
                        getWidth(), getHeight(), new Color(240, 248, 255)
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                // 绘制边框
                g2d.setColor(new Color(200, 200, 200));
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);

                g2d.dispose();
            }
        };
        storyPanel.setOpaque(false);
        storyPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 左侧图片面板
        JPanel imagePanel = new JPanel(new BorderLayout());
        imagePanel.setOpaque(false);
        imagePanel.setPreferredSize(new Dimension(200, 350));

        try {
            // 尝试加载拼图相关图片
            ImageIcon puzzleIcon = null;

            // 尝试加载图片的多种路径
            String[] imagePaths = {
                    "D:\\Java\\课设\\课设代码\\src\\com\\gamecode\\no1\\puzzle.jpg",
                    "/com/gamecode/no1/puzzle.jpg",
                    "src/com/gamecode/no1/puzzle.jpg"
            };

            for (String path : imagePaths) {
                try {
                    if (path.startsWith("D:") || path.startsWith("src/")) {
                        // 绝对路径或相对路径
                        puzzleIcon = new ImageIcon(path);
                        if (puzzleIcon.getIconWidth() > 0) {
                            break;
                        }
                    } else {
                        // 资源路径
                        URL imageURL = getClass().getResource(path);
                        if (imageURL != null) {
                            puzzleIcon = new ImageIcon(imageURL);
                            if (puzzleIcon.getIconWidth() > 0) {
                                break;
                            }
                        }
                    }
                } catch (Exception e) {
                    // 继续尝试下一个路径
                }
            }

            if (puzzleIcon != null && puzzleIcon.getIconWidth() > 0) {
                // 缩放图片到合适大小
                Image img = puzzleIcon.getImage();
                Image scaledImg = img.getScaledInstance(180, 240, Image.SCALE_SMOOTH);
                puzzleIcon = new ImageIcon(scaledImg);

                JLabel imageLabel = new JLabel(puzzleIcon);
                imageLabel.setHorizontalAlignment(JLabel.CENTER);
                imagePanel.add(imageLabel, BorderLayout.CENTER);
            } else {
                // 图片加载失败时显示占位符
                JLabel placeholderLabel = new JLabel("#");
                placeholderLabel.setFont(new Font("微软雅黑", Font.BOLD, 60));
                placeholderLabel.setHorizontalAlignment(JLabel.CENTER);
                placeholderLabel.setForeground(new Color(255, 87, 34));
                imagePanel.add(placeholderLabel, BorderLayout.CENTER);
            }
        } catch (Exception e) {
            // 异常时显示占位符
            JLabel placeholderLabel = new JLabel("#");
            placeholderLabel.setFont(new Font("微软雅黑", Font.BOLD, 60));
            placeholderLabel.setHorizontalAlignment(JLabel.CENTER);
            placeholderLabel.setForeground(new Color(255, 87, 34));
            imagePanel.add(placeholderLabel, BorderLayout.CENTER);
        }

        // 右侧文本面板
        JPanel textPanel = new JPanel(new BorderLayout());
        textPanel.setOpaque(false);

        // 标题
        JLabel titleLabel = new JLabel("智慧拼图挑战", SwingConstants.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setForeground(new Color(255, 87, 34));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        // 创建内容面板用于放置可滚动的文本
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setOpaque(false);

        // 正文内容 - 使用更好的HTML格式
        String storyText = "<html><head><style>" +
                "body { font-family: '微软雅黑'; font-size: 14px; line-height: 1.6; margin: 10px; }" +
                "p { margin: 8px 0; }" +
                "b { color: #333; }" +
                "ul { margin: 5px 0; padding-left: 20px; }" +
                "li { margin: 3px 0; }" +
                "</style></head><body>" +
                "<p>欢迎来到智慧拼图挑战！这是一个考验你观察力和逻辑思维的游戏。</p>" +
                "<p><b>游戏规则：</b></p>" +
                "<ul>" +
                "<li>首先你将看到一张完整的图片，请仔细观察并记住它的样子</li>" +
                "<li>然后图片会被打乱成拼图块，你需要通过移动拼图块来还原原图</li>" +
                "<li>点击拼图块可以将其移动到空白位置</li>" +
                "<li>在规定时间内完成拼图即为胜利</li>" +
                "</ul>" +
                "</body></html>";

        // 使用 JEditorPane 代替 JLabel 以获得更好的HTML渲染
        JEditorPane contentPane = new JEditorPane("text/html", storyText);
        contentPane.setEditable(false);
        contentPane.setOpaque(false);
        contentPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 创建滚动面板
        JScrollPane scrollPane = new JScrollPane(contentPane);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setPreferredSize(new Dimension(400, 300));

        contentPanel.add(scrollPane, BorderLayout.CENTER);

        textPanel.add(titleLabel, BorderLayout.NORTH);
        textPanel.add(contentPanel, BorderLayout.CENTER);

        // 将图片和文本添加到故事面板
        storyPanel.add(imagePanel, BorderLayout.WEST);
        storyPanel.add(textPanel, BorderLayout.CENTER);

        // 底部按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setOpaque(false);

        JButton startButton = new JButton("开始挑战");
        startButton.setFont(new Font("微软雅黑", Font.BOLD, 16));
        startButton.setPreferredSize(new Dimension(120, 45));
        startButton.setBackground(new Color(255, 87, 34));
        startButton.setForeground(Color.WHITE);
        startButton.setFocusPainted(false);
        startButton.addActionListener(e -> {
            storyDialog.dispose();
            startPuzzleGame(); // 启动拼图游戏
        });

        JButton cancelButton = new JButton("返回");
        cancelButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        cancelButton.setPreferredSize(new Dimension(80, 45));
        cancelButton.setBackground(new Color(158, 158, 158));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setFocusPainted(false);
        cancelButton.addActionListener(e -> {
            storyDialog.dispose();
            // 返回时恢复主页面BGM
            bgm.getInstance().playBGM(bgm.MAIN_MENU_BGM);
            setVisible(true); // 重新显示主窗口
        });

        buttonPanel.add(startButton);
        buttonPanel.add(Box.createHorizontalStrut(15));
        buttonPanel.add(cancelButton);

        // 组装主面板
        mainPanel.add(storyPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        storyDialog.add(mainPanel);
        storyDialog.setVisible(true);
    }

    // 显示第二关情景说明弹窗
    // 在 MainGameWindow.java 中替换 showBookShelfStoryDialog() 方法
    private void showBookShelfStoryDialog() {
        JDialog storyDialog = new JDialog(this, "情景说明", true);
        storyDialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        storyDialog.setLayout(new BorderLayout());
        storyDialog.setSize(750, 580); // 增加高度到580
        storyDialog.setLocationRelativeTo(this);

        // 创建主面板 - 使用指定的背景颜色
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(254, 225, 219)); // RGB(254, 225, 219)
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 创建带颜色的矩形面板
        JPanel storyPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // 绘制带颜色的矩形背景
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // 创建渐变背景 - 使用温暖的橙色调
                GradientPaint gradient = new GradientPaint(
                        0, 0, new Color(255, 248, 220),
                        getWidth(), getHeight(), new Color(254, 225, 219)
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                // 绘制边框
                g2d.setColor(new Color(200, 200, 200));
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);

                g2d.dispose();
            }
        };
        storyPanel.setOpaque(false);
        storyPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 左侧图片面板
        JPanel imagePanel = new JPanel(new BorderLayout());
        imagePanel.setOpaque(false);
        imagePanel.setPreferredSize(new Dimension(200, 380)); // 增加高度

        try {
            // 加载图片
            ImageIcon friendIcon = new ImageIcon("D:\\Java\\课设\\课设代码\\src\\com\\gamecode\\no2\\friend.jpg");

            // 如果绝对路径失败，尝试相对路径
            if (friendIcon.getIconWidth() <= 0) {
                URL imageURL = getClass().getResource("/com/gamecode/no2/friend.jpg");
                if (imageURL != null) {
                    friendIcon = new ImageIcon(imageURL);
                }
            }

            if (friendIcon.getIconWidth() > 0) {
                // 缩放图片到合适大小
                Image img = friendIcon.getImage();
                Image scaledImg = img.getScaledInstance(180, 260, Image.SCALE_SMOOTH); // 增加图片高度
                friendIcon = new ImageIcon(scaledImg);

                JLabel imageLabel = new JLabel(friendIcon);
                imageLabel.setHorizontalAlignment(JLabel.CENTER);
                imagePanel.add(imageLabel, BorderLayout.CENTER);
            } else {
                // 图片加载失败时显示占位符
                JLabel placeholderLabel = new JLabel("@");
                placeholderLabel.setFont(new Font("微软雅黑", Font.BOLD, 60));
                placeholderLabel.setHorizontalAlignment(JLabel.CENTER);
                placeholderLabel.setForeground(new Color(76, 175, 80));
                imagePanel.add(placeholderLabel, BorderLayout.CENTER);
            }
        } catch (Exception e) {
            // 异常时显示占位符
            JLabel placeholderLabel = new JLabel("@");
            placeholderLabel.setFont(new Font("微软雅黑", Font.BOLD, 60));
            placeholderLabel.setHorizontalAlignment(JLabel.CENTER);
            placeholderLabel.setForeground(new Color(76, 175, 80));
            imagePanel.add(placeholderLabel, BorderLayout.CENTER);
        }

        // 右侧文本面板
        JPanel textPanel = new JPanel(new BorderLayout());
        textPanel.setOpaque(false);

        // 标题
        JLabel titleLabel = new JLabel("图书馆志愿者任务", SwingConstants.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setForeground(new Color(76, 175, 80));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        // 创建内容面板用于放置可滚动的文本
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setOpaque(false);

        // 正文内容 - 使用更好的HTML格式
        String storyText = "<html><head><style>" +
                "body { font-family: '微软雅黑'; font-size: 14px; line-height: 1.6; margin: 10px; }" +
                "p { margin: 8px 0; }" +
                "b { color: #333; }" +
                "ul { margin: 5px 0; padding-left: 20px; }" +
                "li { margin: 3px 0; }" +
                "</style></head><body>" +
                "<p>你是一名图书馆志愿者，负责将书架上胡乱摆放的书籍三三一组，进行复原。</p>" +
                "<p><b>游戏规则：</b></p>" +
                "<ul>" +
                "<li>选中书本并拖动它，三本同样的书摆放在一个格子里就可消除</li>" +
                "<li>重复操作，在规定时间内整个书架都被清空则视为游戏胜利</li>" +
                "</ul>" +
                "<p><b>特殊功能：</b></p>" +
                "<ul>" +
                "<li><span style='color: #4CAF50; font-weight: bold;'>借书</span>：点击借书按钮即可随机借走一本书，使用后有10秒钟的冷却期</li>" +
                "<li><span style='color: #FF9800; font-weight: bold;'>还书</span>：点击还书按钮则将一次性将所有借走的书都还到指定位置</li>" +
                "</ul>" +
                "<p><b>操作提示：</b></p>" +
                "<ul>" +
                "<li>拖拽书本到目标位置进行移动</li>" +
                "<li>合理利用借书和还书功能来解决困难局面</li>" +
                "<li>注意时间限制，合理规划消除策略</li>" +
                "</ul>" +
                "</body></html>";

        // 使用 JEditorPane 代替 JLabel 以获得更好的HTML渲染
        JEditorPane contentPane = new JEditorPane("text/html", storyText);
        contentPane.setEditable(false);
        contentPane.setOpaque(false);
        contentPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 创建滚动面板
        JScrollPane scrollPane = new JScrollPane(contentPane);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setPreferredSize(new Dimension(400, 350)); // 增加内容区域高度

        contentPanel.add(scrollPane, BorderLayout.CENTER);

        textPanel.add(titleLabel, BorderLayout.NORTH);
        textPanel.add(contentPanel, BorderLayout.CENTER);

        // 将图片和文本添加到故事面板
        storyPanel.add(imagePanel, BorderLayout.WEST);
        storyPanel.add(textPanel, BorderLayout.CENTER);

        // 底部按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setOpaque(false);

        JButton startButton = new JButton("开始游戏");
        startButton.setFont(new Font("微软雅黑", Font.BOLD, 16));
        startButton.setPreferredSize(new Dimension(120, 45));
        startButton.setBackground(new Color(76, 175, 80));
        startButton.setForeground(Color.WHITE);
        startButton.setFocusPainted(false);
        startButton.addActionListener(e -> {
            storyDialog.dispose();
            startBookShelfGame(); // 启动书架消除游戏
        });

        JButton cancelButton = new JButton("返回");
        cancelButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        cancelButton.setPreferredSize(new Dimension(80, 45));
        cancelButton.setBackground(new Color(158, 158, 158));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setFocusPainted(false);
        cancelButton.addActionListener(e -> {
            storyDialog.dispose();
            // 返回时恢复主页面BGM
            bgm.getInstance().playBGM(bgm.MAIN_MENU_BGM);
            setVisible(true); // 重新显示主窗口
        });

        buttonPanel.add(startButton);
        buttonPanel.add(Box.createHorizontalStrut(15));
        buttonPanel.add(cancelButton);

        // 组装主面板
        mainPanel.add(storyPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        storyDialog.add(mainPanel);
        storyDialog.setVisible(true);
    }

    // 启动拼图游戏 - 修复难度判断和路径问题
    private void startPuzzleGame() {
        // 根据难度设置参数
        GameManager.Difficulty difficulty = GameManager.getInstance().getDifficulty();
        int size, timeLimit;
        String resourceFolder;

        switch (difficulty) {
            case EASY:
                size = 3;
                timeLimit = 180; // 3分钟
                resourceFolder = "no1/Simple_resources";
                break;
            case HARD:
                size = 4;
                timeLimit = 240; // 4分钟
                resourceFolder = "no1/Difficult_resources";
                break;
            default:
                size = 3;
                timeLimit = 180;
                resourceFolder = "no1/Simple_resources";
        }

        // 启动拼图游戏 - 确保传递正确的参数
        try {
            new com.gamecode.no1.PuzzleMemoryScreen(size, timeLimit, resourceFolder, this);
        } catch (Exception e) {
            // 如果启动失败，显示错误并返回主界面
            JOptionPane.showMessageDialog(this,
                    "启动拼图游戏失败: " + e.getMessage(),
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
            // 恢复主页面BGM
            bgm.getInstance().playBGM(bgm.MAIN_MENU_BGM);
            setVisible(true);
            e.printStackTrace();
        }
    }

    // 启动书架消除游戏
    private void startBookShelfGame() {
        GameManager.Difficulty difficulty = GameManager.getInstance().getDifficulty();

        // 根据难度选择模式
        com.gamecode.no2.GameMode mode;
        switch (difficulty) {
            case EASY:
                mode = com.gamecode.no2.GameMode.EASY;
                break;
            case HARD:
                mode = com.gamecode.no2.GameMode.HARD;
                break;
            default:
                mode = com.gamecode.no2.GameMode.EASY;
        }

        // 创建 BookShelfGame 实例并显示窗口
        new com.gamecode.no2.BookShelfGame(mode, this).setVisible(true);
    }

    // 启动数织游戏
    private void startNonogramGame() {
        com.gamecode.no3.Main.startGame(this);
    }

    // 更新按钮状态
    private void updateButtonStates() {
        GameManager gameManager = GameManager.getInstance();

        // 获取按钮引用并更新状态
        Component[] components = ((JPanel)getContentPane().getComponent(0)).getComponents();
        for (Component comp : components) {
            if (comp instanceof JButton) {
                JButton button = (JButton) comp;
                String text = button.getText();

                if (text.contains("第一关")) {
                    // 第一关始终可用
                    button.setEnabled(true);
                } else if (text.contains("第二关")) {
                    button.setEnabled(gameManager.isLevelUnlocked(1));
                } else if (text.contains("第三关")) {
                    button.setEnabled(gameManager.isLevelUnlocked(2));
                }

                // 未解锁的关卡显示为灰色
                if (!button.isEnabled()) {
                    button.setForeground(Color.GRAY);
                } else {
                    button.setForeground(Color.BLACK);
                }
            }
        }
    }

    // 关卡完成回调 - 修改为包含BGM控制
    public void onLevelCompleted(int level) {
        GameManager.getInstance().completeLevel(level);

        // 检查是否全部通关
        if (GameManager.getInstance().isAllLevelsCompleted()) {
            showFinalCertificate();
        }

        // 恢复主页面BGM
        bgm.getInstance().playBGM(bgm.MAIN_MENU_BGM);

        // 更新按钮状态
        setVisible(true);
        updateButtonStates();
    }

    // 显示最终奖状
    private void showFinalCertificate() {

        com.gamecode.common.bgm.getInstance().playCertificate();//播放获得奖状音效

        try {
            URL imageURL = getClass().getResource("/com/gamecode/jz.png");
            if (imageURL != null) {
                // 创建一个自定义对话框
                JDialog certificateDialog = new JDialog(this, "全部通关", true);
                certificateDialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
                certificateDialog.setSize(1200, 800); // 设置对话框大小
                certificateDialog.setLocationRelativeTo(this);
                certificateDialog.setLayout(new BorderLayout());

                // 创建显示奖状的标签
                ImageIcon icon = new ImageIcon(imageURL);
                JLabel imageLabel = new JLabel(icon);
                imageLabel.setHorizontalAlignment(JLabel.CENTER);

                // 添加图片标签到对话框
                certificateDialog.add(imageLabel, BorderLayout.CENTER);

                // 显示对话框
                certificateDialog.setVisible(true);
            } else {
                // 如果找不到奖状图片，使用普通消息对话框
                JOptionPane.showMessageDialog(this,
                        "恭喜你！完成了所有关卡！",
                        "全部通关",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            // 发生异常时，使用普通消息对话框
            JOptionPane.showMessageDialog(this,
                    "恭喜你！完成了所有关卡！",
                    "全部通关",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }
    /**
     * 自定义背景面板 - 绘制背景图片
     */
    private class BackgroundPanel extends JPanel {
        private Image backgroundImage;

        public BackgroundPanel() {
            loadBackgroundImage();
        }
        private void loadBackgroundImage() {
            try {
                // 使用相对路径加载图片
                URL imageURL = getClass().getResource("/com/gamecode/begin.png");
                if (imageURL != null) {
                    backgroundImage = new ImageIcon(imageURL).getImage();
                } else {
                    System.err.println("无法找到背景图片: begin.png");
                }
            } catch (Exception e) {
                System.err.println("加载背景图片失败: " + e.getMessage());
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            if (backgroundImage != null) {
                // 缩放图片以适应面板大小
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), null);
            } else {
                // 如果图片加载失败，使用纯色背景
                g.setColor(new Color(240, 248, 255));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        }
    }
}