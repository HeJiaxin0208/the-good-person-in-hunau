package com.gamecode.no3.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import com.gamecode.no3.controller.GameController;

public class GridPanel extends JPanel {
    private static final int Cell_Size = 40;
    private static final Color Cell_Color = new Color(235, 215, 182); // 木头的淡色
    private static final Font word= new Font("Arial Unicode MS", Font.PLAIN, 20);
    private static final String duigou = "\u2713";
    private static final String cha = "\u2717";
    private JButton[][] buttons;
    private GameController controller;
    public GridPanel(GameController controller) {
        this.controller = controller;
        setLayout(new GridLayout(controller.getRows(), controller.getCols()));
        setPreferredSize(new Dimension(500, 500));
        setBackground(Cell_Color);
        buttons = new JButton[controller.getRows()][controller.getCols()];
        for (int i = 0; i < controller.getRows(); i++) {
            for (int j = 0; j < controller.getCols(); j++) {
                final int row = i;
                final int col = j;
                buttons[i][j] = new JButton();
                buttons[i][j].setPreferredSize(new Dimension(Cell_Size + 10, Cell_Size + 10));
                buttons[i][j].setMinimumSize(new Dimension(Cell_Size + 10, Cell_Size + 10));
                buttons[i][j].setFont(word);
                buttons[i][j].setBackground(Cell_Color); // 设置按钮默认背景色为木头的淡色
                buttons[i][j].addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        controller.handleCellClick(row, col);
                    }
                });
                add(buttons[i][j]);
            }
        }
    }
    public void updateCell(int row, int col, boolean isCorrect) {
        Color True_Color = Color.BLACK;
        Color False_Color = Color.RED;
        if (controller.getValue(row, col) == 1) {
            buttons[row][col].setText(duigou);
            if (isCorrect) {
                buttons[row][col].setForeground(True_Color);
            } else {
                buttons[row][col].setForeground(False_Color);
            }
        } else {
            buttons[row][col].setText(cha);
            if (isCorrect) {
                buttons[row][col].setForeground(True_Color);
            } else {
                buttons[row][col].setForeground(False_Color);
            }
        }
        buttons[row][col].setFont(word);
    }
    public void revealCell(int row, int col) {
        Color True_Color = Color.BLACK;
        if (controller.getValue(row, col) == 0) {
            buttons[row][col].setText(cha);
            buttons[row][col].setForeground(True_Color);
            buttons[row][col].setFont(word);
        }
    }
}