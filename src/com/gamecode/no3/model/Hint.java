package com.gamecode.no3.model;

import java.awt.*;
import javax.swing.JLabel;
import java.util.ArrayList;
import java.util.List;

// 提示类，用于跟踪每个提示数字对应的格子及其完成状态
public class Hint {
    private int value; // 提示数字的值
    private List<Point> cells; // 对应的格子坐标
    private int Cnt_Cell; // 已完成的格子数
    private JLabel label; // 对应的标签组件
    private static final Color Finish_Color = new Color(25, 216, 230); // 浅蓝色
    private static final Color Init_Color = Color.GRAY; // 部分完成的提示颜色
    public Hint(int value, JLabel label) {
        this.value = value;
        this.cells = new ArrayList<>();
        this.Cnt_Cell = 0;
        this.label = label;
    }
    public void Add_Cell(int row, int col) {
        cells.add(new Point(row, col));
    }
    public void Date_Hint() {
        Cnt_Cell++;
        Update_Color();
    }
    public void Update_Color() {
        if (Cnt_Cell == value) {
            label.setForeground(Finish_Color);
        } else {
            label.setForeground(Init_Color);
        }
    }
    public boolean Contains_Cell(int row, int col) {
        for (int i = 0; i < cells.size(); i++) {
            Point p = cells.get(i);
            if (p.x == row && p.y == col) {
                return true;
            }
        }
        return false;
    }
}