package com.gamecode.no3;

import com.gamecode.main.MainGameWindow;
import com.gamecode.no3.controller.GameController;
import com.gamecode.no3.gui.GameFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
    }

    // 为主游戏系统提供的启动方法
    public static void startGame(MainGameWindow mainWindow) {
        com.gamecode.common.bgm.getInstance().playLevelBGM(2);//播放第三关BGM

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                // 启动游戏前确保没有重复启动
                new test(mainWindow);
            }
        });
    }
}