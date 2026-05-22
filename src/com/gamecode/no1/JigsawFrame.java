package com.gamecode.no1;

import com.gamecode.common.bgm;
import com.gamecode.main.MainGameWindow;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Random;
import javax.imageio.ImageIO;

public class JigsawFrame extends JFrame {
    private final int SIZE;
    private final int BLOCK_SIZE;
    private final int GAP;
    private BufferedImage originalImage;
    private JButton[] blocks;
    private int emptyIndex;
    private boolean gameCompleted = false;

    // 计时器相关变量
    private final int TIME_LIMIT_SECONDS;
    private int remainingSeconds;
    private JLabel timerLabel;
    private Timer gameTimer;

    // 图片路径和主窗口引用
    private String imagePath;
    private MainGameWindow mainWindow;

    public JigsawFrame(int size, int timeLimitSeconds, String imagePath, MainGameWindow mainWindow) {
        SIZE = size;
        BLOCK_SIZE = (SIZE == 3) ? 100 : 80;
        GAP = (SIZE == 3) ? 5 : 3;
        TIME_LIMIT_SECONDS = timeLimitSeconds;
        remainingSeconds = TIME_LIMIT_SECONDS;
        this.imagePath = imagePath;
        this.mainWindow = mainWindow;

        initUI();
        initGame();
        startTimer();
        setVisible(true);
    }

    private void initUI() {
        setTitle("趣味拼图游戏");
        setSize(SIZE * BLOCK_SIZE + 2 * GAP, SIZE * BLOCK_SIZE + 2 * GAP + 120);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE); // 防止直接关闭

        // 添加窗口关闭监听器
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                handleGameExit(false); // 用户主动退出，不算胜利
            }
        });

        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setResizable(false);
    }

    private void initGame() {
        // 使用文件路径直接加载图片
        try {
            File imageFile = new File(imagePath);
            if (!imageFile.exists()) {
                JOptionPane.showMessageDialog(this, "错误：图片文件不存在: " + imagePath, "错误", JOptionPane.ERROR_MESSAGE);
                handleGameExit(false);
                return;
            }

            originalImage = ImageIO.read(imageFile);
            if (originalImage == null) {
                JOptionPane.showMessageDialog(this, "错误：图片加载失败", "错误", JOptionPane.ERROR_MESSAGE);
                handleGameExit(false);
                return;
            }

            // 调整图片大小以适应拼图块
            int targetSize = SIZE * BLOCK_SIZE;
            Image scaledImage = originalImage.getScaledInstance(targetSize, targetSize, Image.SCALE_SMOOTH);
            originalImage = new BufferedImage(targetSize, targetSize, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = originalImage.createGraphics();
            g2d.drawImage(scaledImage, 0, 0, null);
            g2d.dispose();

        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "错误：图片读取失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            handleGameExit(false);
            return;
        }

        // 计时器标签
        timerLabel = new JLabel(formatTime(remainingSeconds), SwingConstants.CENTER);
        timerLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        timerLabel.setForeground(Color.BLACK);
        add(timerLabel, BorderLayout.NORTH);

        JPanel puzzlePanel = new JPanel();
        puzzlePanel.setLayout(new GridLayout(SIZE, SIZE, GAP, GAP));
        blocks = new JButton[SIZE * SIZE];
        emptyIndex = SIZE * SIZE - 1;

        for (int i = 0; i < blocks.length; i++) {
            blocks[i] = new JButton();
            blocks[i].addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (gameCompleted) return;
                    moveBlock((JButton) e.getSource());
                }
            });
            puzzlePanel.add(blocks[i]);
        }

        shuffleBlocks();
        add(puzzlePanel, BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout());

        JButton resetButton = new JButton("重置游戏");
        resetButton.addActionListener(e -> resetGame());

        JButton backButton = new JButton("返回");
        backButton.addActionListener(e -> handleGameExit(false));

        buttonPanel.add(resetButton);
        buttonPanel.add(backButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void startTimer() {
        gameTimer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                remainingSeconds--;
                timerLabel.setText(formatTime(remainingSeconds));

                // 倒计时动画效果
                if (remainingSeconds <= 60) { // 最后一分钟变红
                    timerLabel.setForeground(Color.RED);
                }

                if (remainingSeconds <= 0) {
                    gameTimer.stop();
                    showGameOverDialog(false); // 时间到，游戏失败
                }
            }
        });
        gameTimer.start();
    }

    private String formatTime(int seconds) {
        int minutes = seconds / 60;
        int secs = seconds % 60;
        return String.format("%02d:%02d", minutes, secs);
    }

    private void showGameOverDialog(boolean isSuccess) {
        gameCompleted = true;

        String message = isSuccess ? "恭喜！拼图成功！" : "时间到！拼图失败！";
        String title = isSuccess ? "游戏胜利" : "游戏失败";
        int messageType = isSuccess ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE;

        // 停止计时器
        if (gameTimer != null && gameTimer.isRunning()) {
            gameTimer.stop();
        }

        // 播放相应的音效
        if (isSuccess) {
            bgm.getInstance().playVictory();
        } else {
            bgm.getInstance().playDefeat();
        }

        // 显示对话框
        int choice = JOptionPane.showOptionDialog(
                this,
                message,
                title,
                JOptionPane.YES_NO_OPTION,
                messageType,
                null,
                new String[]{"返回主页", "重新开始"},
                "返回主页"
        );

        // 处理用户选择
        if (choice == 0) { // 返回主页
            handleGameExit(isSuccess);
        } else { // 重新开始
            // 重新开始时恢复关卡BGM
            bgm.getInstance().playLevelBGM(0);
            resetGame();
        }
    }

    // 处理游戏退出
    private void handleGameExit(boolean isVictory) {
        // 停止计时器
        if (gameTimer != null && gameTimer.isRunning()) {
            gameTimer.stop();
        }

        dispose();

        if (mainWindow != null) {
            if (isVictory) {
                // 通知主窗口第一关完成
                mainWindow.onLevelCompleted(0);
            } else {
                // 失败或退出，恢复主页面BGM并返回主页面
                bgm.getInstance().playBGM(bgm.MAIN_MENU_BGM);
                mainWindow.setVisible(true);
            }
        }
    }

    private void resetGame() {
        gameCompleted = false;
        remainingSeconds = TIME_LIMIT_SECONDS;
        timerLabel.setText(formatTime(remainingSeconds));
        timerLabel.setForeground(Color.BLACK);
        emptyIndex = SIZE * SIZE - 1;
        shuffleBlocks();

        // 重新启动计时器
        if (gameTimer != null) {
            gameTimer.restart();
        } else {
            startTimer();
        }
    }

    private void shuffleBlocks() {
        Random random = new Random();
        int[] indices = new int[SIZE * SIZE];

        // 初始化索引数组（0到n-1）
        for (int i = 0; i < indices.length; i++) {
            indices[i] = i;
        }

        // 固定空白块位置在右下角
        emptyIndex = SIZE * SIZE - 1;

        // 生成可解的随机排列
        do {
            // Fisher-Yates 洗牌算法
            for (int i = indices.length - 2; i > 0; i--) { // 排除最后一个位置（空白块）
                int j = random.nextInt(i + 1);
                swap(indices, i, j);
            }
        } while (!isSolvable(indices));

        // 应用随机排列到拼图块
        for (int i = 0; i < blocks.length; i++) {
            if (i == emptyIndex) {
                blocks[i].setIcon(null);
                blocks[i].setBackground(Color.LIGHT_GRAY);
            } else {
                int x = (indices[i] % SIZE) * BLOCK_SIZE;
                int y = (indices[i] / SIZE) * BLOCK_SIZE;
                BufferedImage blockImage = originalImage.getSubimage(x, y, BLOCK_SIZE, BLOCK_SIZE);
                ImageIcon blockIcon = new ImageIcon(blockImage);
                blocks[i].setIcon(blockIcon);
                blocks[i].setBackground(null);
            }
        }
    }

    private boolean isSolvable(int[] indices) {
        int inversions = 0;

        // 计算逆序数
        for (int i = 0; i < indices.length - 1; i++) { // 排除最后一个位置（空白块）
            for (int j = i + 1; j < indices.length - 1; j++) { // 排除最后一个位置（空白块）
                if (indices[i] > indices[j]) {
                    inversions++;
                }
            }
        }

        // 4x4 拼图：逆序数必须为偶数
        if (SIZE == 4) {
            return inversions % 2 == 0;
        }
        // 3x3 拼图：保持原有逻辑
        else {
            int emptyRow = emptyIndex / SIZE; // 空白块所在行（0-based）
            return (inversions % 2) == (emptyRow % 2);
        }
    }

    private void moveBlock(JButton clickedBlock) {
        int clickedIndex = -1;
        for (int i = 0; i < blocks.length; i++) {
            if (blocks[i] == clickedBlock) {
                clickedIndex = i;
                break;
            }
        }

        if (isAdjacent(clickedIndex, emptyIndex)) {
            swapIcons(clickedIndex, emptyIndex);
            emptyIndex = clickedIndex;
            checkWin();
        }
    }

    private boolean isAdjacent(int a, int b) {
        int rowA = a / SIZE, colA = a % SIZE;
        int rowB = b / SIZE, colB = b % SIZE;
        return Math.abs(rowA - rowB) + Math.abs(colA - colB) == 1;
    }

    private void checkWin() {
        boolean isComplete = true;
        for (int i = 0; i < blocks.length; i++) {
            if (i == emptyIndex) continue;

            int correctIndex = i;
            BufferedImage correctImage = originalImage.getSubimage(
                    (correctIndex % SIZE) * BLOCK_SIZE,
                    (correctIndex / SIZE) * BLOCK_SIZE,
                    BLOCK_SIZE, BLOCK_SIZE);

            ImageIcon currentIcon = (ImageIcon) blocks[i].getIcon();
            if (currentIcon == null) {
                isComplete = false;
                break;
            }

            BufferedImage currentImage = new BufferedImage(
                    BLOCK_SIZE, BLOCK_SIZE, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = currentImage.createGraphics();
            currentIcon.paintIcon(null, g2d, 0, 0);
            g2d.dispose();

            if (!isSameImage(currentImage, correctImage)) {
                isComplete = false;
                break;
            }
        }

        if (isComplete && !gameCompleted) {
            showGameOverDialog(true); // 拼图成功
        }
    }

    private boolean isSameImage(BufferedImage img1, BufferedImage img2) {
        if (img1.getWidth() != img2.getWidth() || img1.getHeight() != img2.getHeight()) {
            return false;
        }
        for (int y = 0; y < img1.getHeight(); y++) {
            for (int x = 0; x < img1.getWidth(); x++) {
                if (img1.getRGB(x, y) != img2.getRGB(x, y)) {
                    return false;
                }
            }
        }
        return true;
    }

    private void swapIcons(int i, int j) {
        ImageIcon iconI = (ImageIcon) blocks[i].getIcon();
        Color bgI = blocks[i].getBackground();
        ImageIcon iconJ = (ImageIcon) blocks[j].getIcon();
        Color bgJ = blocks[j].getBackground();

        blocks[i].setIcon(iconJ);
        blocks[i].setBackground(bgJ);
        blocks[j].setIcon(iconI);
        blocks[j].setBackground(bgI);
    }

    private void swap(int[] array, int i, int j) {
        int temp = array[i];
        array[i] = array[j];
        array[j] = temp;
    }
}