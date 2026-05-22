package com.gamecode.main;

import com.gamecode.common.bgm;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class GameLauncher extends JFrame {

    public GameLauncher() {
        initUI();
    }

    private void initUI() {
        setTitle("三好湘农人");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        //创建主面板
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(new Color(240, 248, 255)); // 淡蓝色背景
        mainPanel.setBorder(BorderFactory.createEmptyBorder(100, 50, 100, 50));

        //游戏标题
        JLabel titleLabel = new JLabel("三好湘农人", SwingConstants.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 48));
        titleLabel.setForeground(new Color(34, 139, 34)); // 深绿色
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        //副标题
        JLabel subtitleLabel = new JLabel("——身体·品德·智慧的校园试炼", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 24));
        subtitleLabel.setForeground(new Color(102, 102, 102)); // 灰色
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        //开始游戏按钮
        JButton startButton = new JButton("开始游戏");
        startButton.setFont(new Font("微软雅黑", Font.BOLD, 20));
        startButton.setPreferredSize(new Dimension(200, 60));
        startButton.setMaximumSize(new Dimension(200, 60));
        startButton.setBackground(new Color(76, 175, 80)); // 绿色
        startButton.setForeground(Color.WHITE);
        startButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        startButton.setFocusPainted(false);

        //按钮点击事件 - 添加BGM播放
        startButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 播放开始游戏音效序列
                bgm.getInstance().playStartGameSequence();

                // 关闭当前窗口，打开难度选择窗口
                dispose();
                new DifficultySelection().setVisible(true);
            }
        });

        //添加组件到面板
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(30));
        mainPanel.add(subtitleLabel);
        mainPanel.add(Box.createVerticalStrut(80));
        mainPanel.add(startButton);

        add(mainPanel);
    }

    public static void main(String[] args) {
        //启动游戏
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new GameLauncher().setVisible(true);
            }
        });
    }
}