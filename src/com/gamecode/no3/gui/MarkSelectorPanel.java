package com.gamecode.no3.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import com.gamecode.no3.controller.GameController;

public class MarkSelectorPanel extends JPanel {
    private static final Font SYMBOL_FONT = new Font("Arial Unicode MS", Font.PLAIN, 20);
    private static final String CHECK_MARK = "\u2713";
    private static final String CROSS_MARK = "\u2717";
    private static final Color color = new Color(235, 215, 182); // 木头的淡色
    private JButton True_Button;
    private JButton False_Button;
    private GameController controller;
    public MarkSelectorPanel(GameController controller) {
        this.controller = controller;
        setLayout(new GridLayout(2, 1));
        setOpaque(false);
        JLabel word = new JLabel("标记类别:", JLabel.CENTER);
        word.setFont(new Font("Arial Unicode MS", Font.PLAIN, 20));
        word.setOpaque(false);
        JPanel Label_Panel = new JPanel(new GridLayout(1, 2));
        Label_Panel.setOpaque(false);
        // 初始化对勾按钮
        True_Button = new JButton(CHECK_MARK);
        True_Button.setFont(SYMBOL_FONT);
        True_Button.setBackground(color); // 设置初始背景色为木头色
        True_Button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                controller.setCurrentMark(1);
                Change_Color();
            }
        });
        // 初始化叉号按钮
        False_Button = new JButton(CROSS_MARK);
        False_Button.setFont(SYMBOL_FONT);
        False_Button.setBackground(color); // 设置初始背景色为木头色
        False_Button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                controller.setCurrentMark(0);
                Change_Color();
            }
        });
        Label_Panel.add(True_Button);
        Label_Panel.add(False_Button);
        add(word);
        add(Label_Panel);
        Change_Color();
    }
    public void Change_Color() {
        if (controller.getCurrentMark() == 0) {
            True_Button.setBackground(Color.LIGHT_GRAY);
            False_Button.setBackground(color); // 恢复默认背景为木头色
        } else {
            False_Button.setBackground(Color.LIGHT_GRAY);
            True_Button.setBackground(color); // 恢复默认背景为木头色
        }
    }
}