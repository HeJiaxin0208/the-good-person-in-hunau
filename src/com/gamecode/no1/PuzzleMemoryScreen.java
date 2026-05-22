package com.gamecode.no1;

import com.gamecode.common.bgm;
import com.gamecode.main.MainGameWindow;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Random;
import javax.imageio.ImageIO;

public class PuzzleMemoryScreen extends JFrame {
    private final int SIZE;
    private final int TIME_LIMIT_SECONDS;
    private BufferedImage originalImage;
    private JLabel imageLabel;
    private JLabel instructionLabel;
    private String selectedImagePath;
    private MainGameWindow mainWindow; // 主窗口引用

    public PuzzleMemoryScreen(int size, int timeLimitSeconds, String resourceFolder, MainGameWindow mainWindow) {
        SIZE = size;
        TIME_LIMIT_SECONDS = timeLimitSeconds;
        this.mainWindow = mainWindow;
        initUI(resourceFolder);
        setTitle("拼图记忆界面");
        setSize(SIZE * 100 + 100, SIZE * 100 + 150);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                returnToMainWindow();
            }
        });

        setLocationRelativeTo(null);
        setResizable(false);
        setVisible(true);
    }

    private void initUI(String resourceFolder) {
        setLayout(new BorderLayout());

        // 根据资源文件夹获取图片路径
        String[] imagePaths = getImagePaths(resourceFolder);

        if (imagePaths.length > 0) {
            Random random = new Random();
            selectedImagePath = imagePaths[random.nextInt(imagePaths.length)];

            try {
                // 使用File读取图片文件
                File file = new File(selectedImagePath);
                if (!file.exists()) {
                    showErrorAndReturn("错误：图片文件不存在: " + selectedImagePath);
                    return;
                }

                // 使用 ImageIO 读取图片
                BufferedImage rawImage = ImageIO.read(file);
                if (rawImage == null) {
                    showErrorAndReturn("错误：不支持的图片格式");
                    return;
                }

                // 缩放图片
                Image scaledImage = rawImage.getScaledInstance(
                        SIZE * 100, SIZE * 100, Image.SCALE_SMOOTH);
                imageLabel = new JLabel(new ImageIcon(scaledImage));
                add(imageLabel, BorderLayout.CENTER);
                originalImage = rawImage; // 保存原始图片用于后续逻辑

            } catch (IOException e) {
                e.printStackTrace();
                showErrorAndReturn("错误：图片读取失败\n" + e.getMessage());
                return;
            }
        } else {
            showErrorAndReturn("错误：未找到图片文件在文件夹: " + resourceFolder);
            return;
        }

        // 说明文字
        instructionLabel = new JLabel("请记住图片的样子，准备开始拼图！", SwingConstants.CENTER);
        instructionLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        add(instructionLabel, BorderLayout.NORTH);

        JButton startButton = new JButton("开始游戏");
        startButton.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        startButton.addActionListener(e -> startGame());

        JButton backButton = new JButton("返回");
        backButton.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        backButton.addActionListener(e -> returnToMainWindow());

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(startButton);
        buttonPanel.add(backButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    // 根据资源文件夹获取图片路径
    private String[] getImagePaths(String resourceFolder) {
        String basePath = "D://我的//课设代码-终极不改版//课设代码//src//com//gamecode//";
        String fullPath = basePath + resourceFolder;

        // 检查文件夹是否存在
        File folder = new File(fullPath);
        if (!folder.exists() || !folder.isDirectory()) {
            System.err.println("资源文件夹不存在: " + fullPath);
            return new String[0];
        }

        // 获取文件夹中的所有图片文件
        File[] files = folder.listFiles((dir, name) -> {
            String lowerName = name.toLowerCase();
            return lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") ||
                    lowerName.endsWith(".png") || lowerName.endsWith(".gif");
        });

        if (files == null || files.length == 0) {
            System.err.println("在文件夹中未找到任何图片文件: " + fullPath);
            return new String[0];
        }

        // 转换为路径字符串数组
        String[] paths = new String[files.length];
        for (int i = 0; i < files.length; i++) {
            paths[i] = files[i].getAbsolutePath();
        }

        System.out.println("找到 " + paths.length + " 个图片文件在文件夹: " + fullPath);
        return paths;
    }

    private void showErrorAndReturn(String message) {
        JOptionPane.showMessageDialog(this, message, "错误", JOptionPane.ERROR_MESSAGE);
        returnToMainWindow();
    }

    private void returnToMainWindow() {
        dispose();
        if (mainWindow != null) {
            // 恢复主页面BGM
            bgm.getInstance().playBGM(bgm.MAIN_MENU_BGM);
            mainWindow.setVisible(true);
        }
    }

    private void startGame() {
        dispose();
        // 直接启动拼图游戏，跳过 GameBackgroundScreen
        new JigsawFrame(SIZE, TIME_LIMIT_SECONDS, selectedImagePath, mainWindow);
    }
}