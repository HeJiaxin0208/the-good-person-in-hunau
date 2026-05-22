package com.gamecode.main;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.net.URL;


public class DifficultySelection extends JFrame {

    public DifficultySelection() {
        initUI();
    }

    private void initUI() {
        setTitle("选择难度");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);//要有关闭操作
        setLocationRelativeTo(null);//居中
        setResizable(false);//不能改尺寸

        //创建背景面板
        BackgroundPanel backgroundPanel = new BackgroundPanel();
        backgroundPanel.setLayout(new BorderLayout());

        //居中显示按钮面板
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false); //搞成透明背景
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(150, 0, 150, 0));

        //标题
        JLabel titleLabel = new JLabel("请选择游戏难度", SwingConstants.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 32));
        titleLabel.setForeground(Color.BLACK);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        //创建难度按钮
        JButton easyButton = createDifficultyButton("简单", GameManager.Difficulty.EASY);
        JButton hardButton = createDifficultyButton("困难", GameManager.Difficulty.HARD);

        //添加组件
        buttonPanel.add(titleLabel);
        buttonPanel.add(Box.createVerticalStrut(60));
        buttonPanel.add(easyButton);
        buttonPanel.add(Box.createVerticalStrut(30));
        buttonPanel.add(hardButton);

        backgroundPanel.add(buttonPanel, BorderLayout.CENTER);
        add(backgroundPanel);
    }

    //创建难度按钮
    private JButton createDifficultyButton(String text, GameManager.Difficulty difficulty) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.BOLD, 24));
        button.setPreferredSize(new Dimension(200, 60));
        button.setMaximumSize(new Dimension(200, 60));

        //设置按钮样式：透明底、黑色字、黑色框
        button.setBackground(new Color(255, 255, 255, 100)); //半透明白色背景
        button.setForeground(Color.BLACK);
        button.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);//居中
        button.setFocusPainted(false);

        //按钮点击事件
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                //设置选中的难度
                GameManager.getInstance().setDifficulty(difficulty);
                //关闭当前窗口，打开主游戏窗口
                dispose();
                new MainGameWindow().setVisible(true);
            }
        });

        return button;
    }


    private class BackgroundPanel extends JPanel {
        private Image backgroundImage;

        public BackgroundPanel() {
            loadBackgroundImage();
        }

        private void loadBackgroundImage() {
            try {
                // 使用相对路径加载图片
                URL imageURL = getClass().getResource("/com/gamecode/classroom.jpg");
                if (imageURL != null) {
                    backgroundImage = new ImageIcon(imageURL).getImage();
                } else {
                    System.err.println("无法找到背景图片: classroom.jpg");
                }
            } catch (Exception e) {//捕捉错误
                System.err.println("加载背景图片失败: " + e.getMessage());//显示具体错误信息
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            if (backgroundImage != null) {
                //计算图片显示位置，而且要保持图片比例，高度填满，居中显示
                int panelWidth = getWidth();
                int panelHeight = getHeight();

                int imageWidth = backgroundImage.getWidth(null);
                int imageHeight = backgroundImage.getHeight(null);

                //以高度为准，计算缩放比例
                double scale = (double) panelHeight / imageHeight;
                int scaledWidth = (int) (imageWidth * scale);
                int scaledHeight = panelHeight;

                //居中显示图片
                int x = (panelWidth - scaledWidth) / 2;

                //如果图片宽度不够，先填充背景色
                if (scaledWidth < panelWidth) {
                    g.setColor(new Color(240, 248, 255));
                    g.fillRect(0, 0, panelWidth, panelHeight);
                }

                //画图
                g.drawImage(backgroundImage, x, 0, scaledWidth, scaledHeight, null);
            } else {
                //如果图片加载失败，使用纯色背景
                g.setColor(new Color(240, 248, 255));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        }
    }
}