package com.gamecode.no2;

public enum GameMode {
    EASY(3, 5, 180),    //简单模式：3×3格子，5种颜色，3分钟
    HARD(5, 9, 600);    //困难模式：5×5格子，9种颜色，5分钟

    private final int gridSize;
    private final int colorCount;
    private final int timeLimit; //按秒进行时间限制

    GameMode(int gridSize, int colorCount, int timeLimit) {
        this.gridSize = gridSize;
        this.colorCount = colorCount;
        this.timeLimit = timeLimit;
    }

    public int getGridSize() {
        return gridSize;
    }

    public int getColorCount() {
        return colorCount;
    }

    public int getTimeLimit() {
        return timeLimit;
    }

    public int getTotalSlots() {
        return gridSize * gridSize;
    }

    public int getBooksPerSlot() {
        return gridSize == 3 ? 10 : 12; //简单模式10本，困难模式12本
    }

    public int getTotalBooks() {
        return getTotalSlots() * getBooksPerSlot();
    }
}