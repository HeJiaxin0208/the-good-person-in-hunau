package com.gamecode.main;


public class GameManager {
    //枚举两种难度
    public enum Difficulty {
        EASY("简单", 1),
        HARD("困难", 2);

        private String name;
        private int level;

        Difficulty(String name, int level) {
            this.name = name;
            this.level = level;
        }

        public String getName() { return name; }
        public int getLevel() { return level; }
    }

    //单例模式
    private static GameManager instance;

    //游戏状态
    private Difficulty currentDifficulty = Difficulty.EASY;
    private boolean[] levelCompleted = new boolean[3]; // 三关的完成状态

    private GameManager() {
        //初始化：只有第一关可以玩
        levelCompleted[0] = false;
        levelCompleted[1] = false;
        levelCompleted[2] = false;
    }

    //获取游戏管理器实例
    public static GameManager getInstance() {
        if (instance == null) {
            instance = new GameManager();
        }
        return instance;
    }

    //设置游戏难度
    public void setDifficulty(Difficulty difficulty) {
        this.currentDifficulty = difficulty;
    }

    //获取当前难度
    public Difficulty getDifficulty() {
        return currentDifficulty;
    }

    //检查关卡是否解锁
    public boolean isLevelUnlocked(int level) {
        if (level == 0) return true; // 第一关总是解锁的
        return levelCompleted[level - 1]; // 前一关完成才解锁
    }

    //完成关卡
    public void completeLevel(int level) {
        if (level >= 0 && level < 3) {
            levelCompleted[level] = true;
            System.out.println("恭喜完成第" + (level + 1) + "关！");
        }
    }

    //检查是否全部通关
    public boolean isAllLevelsCompleted() {
        return levelCompleted[0] && levelCompleted[1] && levelCompleted[2];
    }

    //重置游戏进度
    public void resetProgress() {
        levelCompleted[0] = false;
        levelCompleted[1] = false;
        levelCompleted[2] = false;
    }

    //获取关卡名称
    public String getLevelName(int level) {
        switch (level) {
            case 0: return "第一关：拼图游戏";
            case 1: return "第二关：书架消除";
            case 2: return "第三关：数织游戏";
            default: return "未知关卡";
        }
    }
}