package com.gamecode.no3.controller;
import com.gamecode.no3.gui.GridPanel;
import com.gamecode.no3.model.GameGrid;
import com.gamecode.no3.model.Hint;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.image.BufferedImage;
import java.io.File;
import com.gamecode.main.MainGameWindow;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Timer;

public class GameController {
        private MainGameWindow mainWindow; // 添加主窗口引用
        private GameGrid gamegrid;
        private boolean[][] Cell_Revealed;
        private int False_Count = 0;
        private int Label = 1; // 初始自动选择√标记
        private List<List<Hint>> Hang_Hint;
        private List<List<Hint>> Lie_Hint;
        private GridPanel Panel;

        // 修改构造函数，添加主窗口引用
        public GameController(MainGameWindow mainWindow) {
            this.mainWindow = mainWindow;
            gamegrid = new GameGrid();
            Cell_Revealed = new boolean[gamegrid.Get_Hang()][gamegrid.Get_Lie()];
            Hang_Hint = new ArrayList<>(gamegrid.Get_Hang());
            Lie_Hint = new ArrayList<>(gamegrid.Get_Lie());
            for (int i = 0; i < gamegrid.Get_Hang(); i++) {
                Hang_Hint.add(new ArrayList<>());
            }
            for (int j = 0; j < gamegrid.Get_Lie(); j++) {
                Lie_Hint.add(new ArrayList<>());
            }
        }
    public void Set_Panel(GridPanel Panel) {
        this.Panel = Panel;
    }
    // 关联提示数字与对应的格子
    public void relevance() {
        // 处理行提示
        for (int i = 0; i < gamegrid.Get_Hang(); i++) {
            List<Hint> Hang_Solo_Hint = Hang_Hint.get(i);
            int index = 0;
            int j = 0;
            while (j < gamegrid.Get_Lie()) {
                if (gamegrid.Get_Value(i, j) == 1) {
                    // 找到连续的1
                    int start = j;
                    while (j < gamegrid.Get_Lie() && gamegrid.Get_Value(i, j) == 1) {
                        j++;
                    }
                    int length = j - start;
                    // 将这些格子添加到对应的提示对象
                    if (index < Hang_Solo_Hint.size()) {
                        Hint hint = Hang_Solo_Hint.get(index);
                        for (int k = start; k < j; k++) {
                            hint.Add_Cell(i, k);
                        }
                        index++;
                    }
                } else {
                    j++;
                }
            }
        }
        // 处理列提示
        for (int j = 0; j < gamegrid.Get_Lie(); j++) {
            List<Hint> Lie_Solo_Hint = Lie_Hint.get(j);
            int index = 0;
            int i = 0;
            while (i < gamegrid.Get_Hang()) {
                if (gamegrid.Get_Value(i, j) == 1) {
                    // 找到连续的1
                    int start = i;
                    while (i < gamegrid.Get_Hang() && gamegrid.Get_Value(i, j) == 1) {
                        i++;
                    }
                    int length = i - start;
                    // 将这些格子添加到对应的提示对象
                    if (index < Lie_Solo_Hint.size()) {
                        Hint hint = Lie_Solo_Hint.get(index);
                        for (int k = start; k < i; k++) {
                            hint.Add_Cell(k, j);
                        }
                        index++;
                    }
                } else {
                    i++;
                }
            }
        }
    }
    // 更新提示完成状态
    private void updateHintCompletion(int row, int col) {
        // 更新行提示
        List<Hint> rowHintObjects = Hang_Hint.get(row);
        for (Hint hint : rowHintObjects) {
            if (hint.Contains_Cell(row, col)) {
                hint.Date_Hint();
                break;
            }
        }
        // 更新列提示
        List<Hint> colHintObjects = Lie_Hint.get(col);
        for (Hint hint : colHintObjects) {
            if (hint.Contains_Cell(row, col)) {
                hint.Date_Hint();
                break;
            }
        }
    }
    // 检查并显示整行
    private void checkAndRevealRow(int row) {
        int remainingOnes = 0;
        for (int j = 0; j < gamegrid.Get_Lie(); j++) {
            if (gamegrid.Get_Value(row, j) == 1 && !Cell_Revealed[row][j]) {
                remainingOnes++;
            }
        }
        if (remainingOnes == 0) {
            for (int j = 0; j < gamegrid.Get_Lie(); j++) {
                if (gamegrid.Get_Value(row, j) == 0 && !Cell_Revealed[row][j]) {
                    Panel.revealCell(row, j);
                    Cell_Revealed[row][j] = true;
                }
            }
        }
    }
    // 检查并显示整列
    private void checkAndRevealColumn(int col) {
        int remainingOnes = 0;
        for (int i = 0; i < gamegrid.Get_Hang(); i++) {
            if (gamegrid.Get_Value(i, col) == 1 && !Cell_Revealed[i][col]) {
                remainingOnes++;
            }
        }
        if (remainingOnes == 0) {
            for (int i = 0; i < gamegrid.Get_Hang(); i++) {
                if (gamegrid.Get_Value(i, col) == 0 && !Cell_Revealed[i][col]) {
                    Panel.revealCell(i, col);
                    Cell_Revealed[i][col] = true;
                }
            }
        }
    }
    // 检查游戏是否完成
    private void checkGameCompletion() {
        for (int i = 0; i < gamegrid.Get_Hang(); i++) {
            for (int j = 0; j < gamegrid.Get_Lie(); j++) {
                if (!Cell_Revealed[i][j]) {
                    return; // 还有未揭示的单元格，游戏未完成
                }
            }
        }

        com.gamecode.common.bgm.getInstance().stopBGM();//停止关卡BGM
        com.gamecode.common.bgm.getInstance().playVictory();//播放胜利音效

        // 游戏完成，显示成功消息
        JOptionPane.showMessageDialog(
                Panel.getTopLevelAncestor(),
                "恭喜你完成了数织游戏！",
                "游戏完成",
                JOptionPane.INFORMATION_MESSAGE
        );

        // 通知主窗口关卡已完成
        if (mainWindow != null) {
            mainWindow.onLevelCompleted(2); // 第三关的关卡号为2
        }

        // 关闭当前游戏窗口
        if (Panel.getTopLevelAncestor() instanceof JFrame) {
            ((JFrame) Panel.getTopLevelAncestor()).dispose();
        }

        // 返回主页面
        if (mainWindow != null) {
            mainWindow.setVisible(true);
        }
    }

    // 检查标记情况并返回是否正确
    private boolean checkMark(int row, int col, int expectedValue) {
        if (gamegrid.Get_Value(row, col) != expectedValue) {
            com.gamecode.common.bgm.getInstance().setBGMVolume(0.3f);//暂时降低BGM音量，播放错误音效
            com.gamecode.common.bgm.getInstance().playLevel3Error();//播放第三关错误音效

            Timer volumeTimer = new Timer(1500, e -> {//延迟恢复BGM音量
                com.gamecode.common.bgm.getInstance().setBGMVolume(1.0f);
            });
            volumeTimer.setRepeats(false);
            volumeTimer.start();

            False_Count++;
            if (False_Count >= 2) {
                com.gamecode.common.bgm.getInstance().stopBGM();//停止关卡BGM，播放失败音效
                com.gamecode.common.bgm.getInstance().playDefeat();

                JOptionPane.showMessageDialog(mainWindow, "错误达到两次，游戏结束！", "游戏结束", JOptionPane.INFORMATION_MESSAGE);
                // 关闭当前游戏窗口
                if (Panel.getTopLevelAncestor() instanceof JFrame) {
                    ((JFrame) Panel.getTopLevelAncestor()).dispose();
                }
                // 返回主页面
                if (mainWindow != null) {
                    com.gamecode.common.bgm.getInstance().playBGM(com.gamecode.common.bgm.MAIN_MENU_BGM);
                    mainWindow.setVisible(true);
                }
                return false;
            } else {
                JOptionPane.showMessageDialog(mainWindow, "标记错误！", "错误", JOptionPane.INFORMATION_MESSAGE);
            }
            return false;
        }
        return true;
    }


    public void handleCellClick(int row, int col) {
        if (!Cell_Revealed[row][col]) {
            // 检查标记是否正确
            boolean isCorrect = checkMark(row, col, Label);
            // 揭示单元格
            Cell_Revealed[row][col] = true;
            // 更新单元格显示
            Panel.updateCell(row, col, isCorrect);
            // 如果格子是1，无论标记是否正确，都更新提示完成状态
            if (gamegrid.Get_Value(row, col) == 1) {
                updateHintCompletion(row, col);
            }
            // 检查行和列是否可以完全揭示
            checkAndRevealRow(row);
            checkAndRevealColumn(col);
            // 检查游戏是否完成
            checkGameCompletion();
        }
    }
    public List<Integer> getHintsForRow(int row) {
        return gamegrid.Get_Hang_Hint(row);
    }
    public List<Integer> getHintsForColumn(int col) {
        return gamegrid.Get_Lie_Hint(col);
    }
    public int getValue(int row, int col) {
        return gamegrid.Get_Value(row, col);
    }
    public int getRows() {
        return gamegrid.Get_Hang();
    }
    public int getCols() {
        return gamegrid.Get_Lie();
    }
    public void setCurrentMark(int currentMark) {
        this.Label = currentMark;
    }
    public int getCurrentMark() {
        return Label;
    }
    public List<List<Hint>> getRowHints() {
        return Hang_Hint;
    }
    public List<List<Hint>> getColHints() {
        return Lie_Hint;
    }
}