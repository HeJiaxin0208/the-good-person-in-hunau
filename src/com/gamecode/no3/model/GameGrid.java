package com.gamecode.no3.model;

import com.gamecode.main.GameManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameGrid {
    private int Hang;
    private int Lie;
    private static final double odds = 0.6; // 调整 1 的概率为 50%
    private int[][] gridvalue;
    public GameGrid() {
        GameManager.Difficulty difficulty = GameManager.getInstance().getDifficulty();

        // 根据难度设置网格大小
        if (difficulty == GameManager.Difficulty.HARD) {
            this.Hang = 10;
            this.Lie = 10;
        } else {
            this.Hang = 5;
            this.Lie = 5;
        }
        gridvalue = new int[Hang][Lie];
        Random random = new Random();
        // 确保不会生成全 0 的行或列
        do {
            for (int i = 0; i < Hang; i++) {
                for (int j = 0; j < Lie; j++) {
                    if (random.nextDouble() < odds) {
                        gridvalue[i][j] = 1;
                    } else {
                        gridvalue[i][j] = 0;
                    }
                }
            }
        } while (All_Zero());
    }
    // 检查是否有全 0 的行或列
    private boolean All_Zero() {
        for (int i = 0; i < Hang; i++) {
            boolean allzero = true;
            for (int j = 0; j < Lie; j++) {
                if (gridvalue[i][j] == 1) {
                    allzero = false;
                    break;
                }
            }
            if (allzero) return true;
        }
        for (int j = 0; j < Lie; j++) {
            boolean allzero = true;
            for (int i = 0; i < Hang; i++) {
                if (gridvalue[i][j] == 1) {
                    allzero = false;
                    break;
                }
            }
            if (allzero) return true;
        }
        return false;
    }
    // 正确计算行提示
    public List<Integer> Get_Hang_Hint(int row) {
        List<Integer> hint = new ArrayList<>();
        int count = 0;
        for (int j = 0; j < Lie; j++) {
            if (gridvalue[row][j] == 1) {
                count++;
            } else {
                if (count > 0) {
                    hint.add(count);
                    count = 0;
                }
            }
        }
        // 处理行末的连续 1
        if (count > 0) {
            hint.add(count);
        }
        return hint;
    }
    // 正确计算列提示
    public List<Integer> Get_Lie_Hint(int col) {
        List<Integer> hint = new ArrayList<>();
        int count = 0;
        for (int i = 0; i < Hang; i++) {
            if (gridvalue[i][col] == 1) {
                count++;
            } else {
                if (count > 0) {
                    hint.add(count);
                    count = 0;
                }
            }
        }
        // 处理列末的连续 1
        if (count > 0) {
            hint.add(count);
        }
        return hint;
    }
    public int Get_Value(int row, int col) {
        return gridvalue[row][col];
    }
    public int Get_Hang() {
        return Hang;
    }
    public int Get_Lie() {
        return Lie;
    }
}