package com.gamecode.no2;

import java.util.*;

//游戏控制器类，用来实现模式切换和借还书功能
class GameController {
    private static final int SLOT_CAPACITY = 3;//一个格子最多有三本书

    private GameMode gameMode;//现在的游戏模式
    private int gridSize;//对应的是3*3还是5*5
    private int booksPerSlot;//每个格子多少本书
    private int totalSlots;//总共多少本书

    private BookSlot[][] gameBoard;//游戏棋盘，二维数组存储每个格子的书籍槽信息
    private Random random;//随机生成书籍颜色
    private int score;//当前得分
    private boolean skillOnCooldown;//技能是否处于冷却状态

    private Map<BookColor, Integer> bookPool;//每种书颜色剩多少
    private Map<BookColor, Integer> totalBooks;//每种颜色初始有多少
    private int generatedBooksCount;
    private int totalBooksCount;
    private int totalEliminatedBooks;

    //借书队列管理
    private Queue<BookColor> borrowedBooksQueue; //被借走的书会放入这个队列，因为先借先还

    //每个格子的轮次管理
    private int[][] slotRounds;
    private int[][] slotBooksProcessed;

    public GameController(GameMode mode) {//初始化
        this.gameMode = mode;
        this.gridSize = mode.getGridSize();
        this.booksPerSlot = mode.getBooksPerSlot();
        this.totalSlots = mode.getTotalSlots();

        gameBoard = new BookSlot[gridSize][gridSize];
        random = new Random();
        bookPool = new HashMap<>();
        totalBooks = new HashMap<>();
        slotRounds = new int[gridSize][gridSize];
        slotBooksProcessed = new int[gridSize][gridSize];

        //初始化借书队列
        borrowedBooksQueue = new LinkedList<>();

        //初始化所有槽位
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                gameBoard[i][j] = new BookSlot();
            }
        }
    }

    public void initializeGame() {
        score = 0;
        skillOnCooldown = false;
        generatedBooksCount = 0;
        totalEliminatedBooks = 0;

        //清空借书队列
        borrowedBooksQueue.clear();

        //清空所有槽位
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                gameBoard[i][j].clear();
                slotRounds[i][j] = 0;
                slotBooksProcessed[i][j] = 0;
            }
        }

        //计算并初始化书籍池
        initializeBookPool();

        //生成初始书籍
        generateInitialBooks();
    }

    private void initializeBookPool() {
        BookColor[] availableColors = getAvailableColors();//根据游戏模式获取可用颜色
        int colorsCount = availableColors.length;

        totalBooksCount = gameMode.getTotalBooks();//计算总书籍数

        int booksPerColor = totalBooksCount / colorsCount;//每种颜色的书籍数量必须是3的倍数
        if (booksPerColor % 3 != 0) {
            booksPerColor = ((booksPerColor / 3) + 1) * 3; //向上取到3的倍数
            totalBooksCount = booksPerColor * colorsCount; //重新算总数
        }

        for (BookColor color : availableColors) {//初始化书籍池
            bookPool.put(color, booksPerColor);
            totalBooks.put(color, booksPerColor);
        }

        System.out.println("初始化书籍池 - " + gameMode + ":");
        System.out.println("颜色数量: " + colorsCount);
        System.out.println("每种颜色: " + booksPerColor + "本");
        System.out.println("总书籍数: " + totalBooksCount);
    }

    private BookColor[] getAvailableColors() {
        BookColor[] allColors = BookColor.values();
        int colorCount = gameMode.getColorCount();

        BookColor[] result = new BookColor[colorCount];//返回前N种颜色
        System.arraycopy(allColors, 0, result, 0, colorCount);
        return result;
    }

    private void generateInitialBooks() {
        for (int i = 0; i < gridSize; i++) {//在每个槽位生成初始书籍，确保总体平衡
            for (int j = 0; j < gridSize; j++) {
                int bookCount = random.nextInt(3) + 1;//初始生成1-3本书
                generateBooksForSlot(i, j, bookCount);
                slotRounds[i][j] = 1; //这是第一轮
            }
        }
    }

    private void generateBooksForSlot(int row, int col, int count) {
        BookSlot slot = gameBoard[row][col];

        int actualCount = Math.min(count, SLOT_CAPACITY - slot.getBooks().size());//限制生成数量，不超过槽位容量

        List<BookColor> usedColors = new ArrayList<>();//生成书籍时确保不会有重复颜色
        for (int i = 0; i < actualCount; i++) {
            BookColor color = getNextBookColor(usedColors);
            if (color != null) {
                slot.addBook(new Book(color));
                bookPool.put(color, bookPool.get(color) - 1);//现在是从书籍池中取书，所以是减少计数
                generatedBooksCount++;
                slotBooksProcessed[row][col]++; //记录处理的书籍数量
                usedColors.add(color);
            }
        }
    }

    private BookColor getNextBookColor(List<BookColor> excludeColors) {//获取下一本书的颜色
        //直接从书籍池中选择借啥书，而且借书队列中的书只能通过玩家主动还书使用，不能被自动填回去
        return selectRandomAvailableColorExcluding(excludeColors);
    }

    private void generateReplacementBooks(int row, int col) {
        BookSlot slot = gameBoard[row][col];

        if (slotBooksProcessed[row][col] >= booksPerSlot) {
            System.out.println("格子(" + row + "," + col + ")已完成所有轮次，不再生成新书");//检查这个格子是否还应该生成新书
            return; //这个格子已经处理完所有应该处理的书籍
        }


        if (!slot.getBooks().isEmpty()) {
            return; //只有格子完全空了才补充新书，要是格子还有书就不用补充
        }

        int remainingBooks = booksPerSlot - slotBooksProcessed[row][col];//计算这个格子还需要处理多少本书
        int booksToGenerate = Math.min(3, remainingBooks); //最多生成3本

        System.out.println("格子(" + row + "," + col + ")空了，生成" + booksToGenerate + "本新书，已处理:" +
                slotBooksProcessed[row][col] + "/" + booksPerSlot);

        List<BookColor> generatedColors = new ArrayList<>();//生成新书，确保不会有3本颜色一样
        for (int i = 0; i < booksToGenerate; i++) {
            BookColor color = getNextBookColor(generatedColors);
            if (color != null) {
                slot.addBook(new Book(color));
                bookPool.put(color, bookPool.get(color) - 1);//从书籍池中取书，所以减少计数
                generatedBooksCount++;
                slotBooksProcessed[row][col]++;
                generatedColors.add(color);
            } else {
                System.out.println("没有可用的书籍颜色了");
                break;
            }
        }

        if (booksToGenerate > 0) {
            slotRounds[row][col]++;
            System.out.println("格子(" + row + "," + col + ")进入第" + slotRounds[row][col] + "轮");
        }
    }

    private BookColor selectRandomAvailableColorExcluding(List<BookColor> excludeColors) {
        BookColor[] availableColors = getAvailableColors();//只从当前模式可用的颜色中选择
        List<BookColor> candidateColors = new ArrayList<>();

        for (BookColor color : availableColors) {
            if (bookPool.get(color) > 0 && !excludeColors.contains(color)) {
                candidateColors.add(color);
            }
        }

        if (candidateColors.isEmpty()) {
            for (BookColor color : availableColors) {//如果排除后没有可用颜色，则从所有有剩余的颜色中选择
                if (bookPool.get(color) > 0) {
                    candidateColors.add(color);
                }
            }
        }

        if (candidateColors.isEmpty()) {
            return null;
        }

        return candidateColors.get(random.nextInt(candidateColors.size()));
    }

    public boolean canMoveBook(int fromRow, int fromCol, int bookIndex, int toRow, int toCol) {
        if (!isValidPosition(fromRow, fromCol) || !isValidPosition(toRow, toCol)) {//检查坐标有效性
            return false;
        }

        if (bookIndex >= gameBoard[fromRow][fromCol].getBooks().size()) {//检查源位置是否有书
            return false;
        }

        if (gameBoard[toRow][toCol].getBooks().size() >= SLOT_CAPACITY) {//检查目标位置是否有空间
            return false;
        }

        return true;
    }

    public void moveBook(int fromRow, int fromCol, int bookIndex, int toRow, int toCol) {
        Book book = gameBoard[fromRow][fromCol].removeBook(bookIndex);
        gameBoard[toRow][toCol].addBook(book);

        processEliminations();//处理消除

        checkAndRefillEmptySlots();//检查是否有空格子需要补充新书
    }

    private void processEliminations() {
        boolean eliminated = false;
        int eliminationRounds = 0;

        do {
            eliminated = false;
            eliminationRounds++;

            for (int i = 0; i < gridSize; i++) {
                for (int j = 0; j < gridSize; j++) {
                    if (gameBoard[i][j].checkForElimination()) {
                        score += 100 * eliminationRounds;
                        totalEliminatedBooks += 3; //每次消除3本书
                        eliminated = true;

                        com.gamecode.common.bgm.getInstance().playLevel2Elimination();//播放第二关消除音效
                        System.out.println("消除了3本书，总消除数: " + totalEliminatedBooks + "/" + totalBooksCount);

                        //消除后格子变空，会在checkAndRefillEmptySlots中统一处理补充
                    }
                }
            }
        } while (eliminated && eliminationRounds < 5); // 限制循环次数
    }

    private void checkAndRefillEmptySlots() {
        for (int i = 0; i < gridSize; i++) {//检查所有格子，如果空了就补充新书
            for (int j = 0; j < gridSize; j++) {
                if (gameBoard[i][j].getBooks().isEmpty()) {
                    generateReplacementBooks(i, j);
                }
            }
        }
    }

    public boolean canUseSkill() {
        return !skillOnCooldown;
    }

    public void useSkill() {
        if (skillOnCooldown) return;

        Book borrowedBook = findAndBorrowAnyBook();//随机选一本书并借走放入队列
        if (borrowedBook != null) {
            score += 50;
            skillOnCooldown = true; // 设置冷却状态

            borrowedBooksQueue.offer(borrowedBook.getColor());//把借走的书放入队列
            System.out.println("借走了一本" + borrowedBook.getColor() + "书，稍后会重新生成");

            processEliminations();

            checkAndRefillEmptySlots();//检查是否有空格子需要补充新书
        }
    }

    //检查是否可以还书
    public boolean canReturnBook() {
        return !borrowedBooksQueue.isEmpty();
    }

    //获取借书数量
    public int getBorrowedBooksCount() {
        return borrowedBooksQueue.size();
    }

    //检查指定位置是否可以还书
    public boolean canReturnBookTo(int row, int col) {
        if (!isValidPosition(row, col)) {
            return false;
        }

        //检查该位置是否有空间
        return gameBoard[row][col].getBooks().size() < SLOT_CAPACITY;
    }

    //还书到指定位置
    public boolean returnBook(int row, int col) {
        if (!canReturnBook() || !canReturnBookTo(row, col)) {
            return false;
        }

        //从借书队列中取出一本书
        BookColor returnedColor = borrowedBooksQueue.poll();
        if (returnedColor != null) {
            //将书放到指定位置
            Book returnedBook = new Book(returnedColor);
            gameBoard[row][col].addBook(returnedBook);

            System.out.println("还书: " + returnedColor + " 到位置(" + row + "," + col + ")");

            //处理可能的消除
            processEliminations();

            //检查是否有空格子需要补充新书
            checkAndRefillEmptySlots();

            return true;
        }

        return false;
    }

    //获取借书队列中的所有书籍颜色（用于UI显示）
    public List<BookColor> getBorrowedBookColors() {
        return new ArrayList<>(borrowedBooksQueue);
    }

    //重置技能冷却状态的方法（由UI调用）
    public void resetSkillCooldown() {
        skillOnCooldown = false;
    }

    //修改方法名和逻辑：借书而不是移除
    private Book findAndBorrowAnyBook() {
        //寻找任意一本书并借走
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                List<Book> books = gameBoard[i][j].getBooks();
                if (!books.isEmpty()) {
                    //借书不算作真正的消除，所以不增加totalEliminatedBooks
                    System.out.println("借走了一本书，将会稍后重新生成");
                    return gameBoard[i][j].removeBook(0);
                }
            }
        }
        return null;
    }

    //添加时间奖励分数的方法
    public void addTimeBonus(int bonus) {
        score += bonus;
        System.out.println("时间奖励: " + bonus + " 分，当前总分: " + score);
    }

    public boolean isGameWon() {
        //修改胜利条件：考虑借书队列中的书
        //真正的胜利条件：所有书都被消除了，且借书队列为空
        boolean allBooksEliminated = (totalEliminatedBooks >= totalBooksCount);
        boolean noBorrowedBooks = borrowedBooksQueue.isEmpty();

        //另一种检查方式：所有格子都空了，书籍池也空了
        boolean allSlotsEmpty = true;
        boolean allBooksUsed = true;

        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                if (!gameBoard[i][j].getBooks().isEmpty()) {
                    allSlotsEmpty = false;
                    break;
                }
            }
            if (!allSlotsEmpty) break;
        }

        for (BookColor color : getAvailableColors()) {
            if (bookPool.get(color) > 0) {
                allBooksUsed = false;
                break;
            }
        }

        boolean gameWon = allSlotsEmpty && allBooksUsed && noBorrowedBooks;

        System.out.println("胜利检查 - 已消除: " + totalEliminatedBooks + "/" + totalBooksCount +
                ", 借书队列: " + borrowedBooksQueue.size() +
                ", 所有格子空: " + allSlotsEmpty +
                ", 书籍池空: " + allBooksUsed +
                ", 胜利: " + gameWon);

        return gameWon;
    }

    private boolean isValidPosition(int row, int col) {
        return row >= 0 && row < gridSize && col >= 0 && col < gridSize;
    }

    public BookSlot getSlot(int row, int col) {
        return gameBoard[row][col];
    }

    public int getScore() {
        return score;
    }

    public int getGeneratedBooksCount() {
        return generatedBooksCount;
    }

    public int getTotalBooksCount() {
        return totalBooksCount;
    }

    public int getTotalEliminatedBooks() {
        return totalEliminatedBooks;
    }
}

//书籍槽位类
class BookSlot {
    private List<Book> books;

    public BookSlot() {
        books = new ArrayList<>();
    }

    public void addBook(Book book) {
        if (books.size() < 3) {
            books.add(book);
        }
    }

    public Book removeBook(int index) {
        if (index >= 0 && index < books.size()) {
            return books.remove(index);
        }
        return null;
    }

    public boolean checkForElimination() {
        if (books.size() == 3) {
            BookColor firstColor = books.get(0).getColor();
            if (books.stream().allMatch(book -> book.getColor() == firstColor)) {
                books.clear();
                return true;
            }
        }
        return false;
    }

    public List<Book> getBooks() {
        return new ArrayList<>(books);
    }

    public void clear() {
        books.clear();
    }
}

//书籍类
class Book {
    private BookColor color;

    public Book(BookColor color) {
        this.color = color;
    }

    public BookColor getColor() {
        return color;
    }
}

//书籍颜色枚举 - 扩展到9种颜色
enum BookColor {
    RED, GREEN, BLUE, YELLOW, PURPLE, ORANGE, PINK, CYAN, BROWN
}