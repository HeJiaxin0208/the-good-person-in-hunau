package com.gamecode.no2;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.dnd.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

//支持动态尺寸和还书功能
public class BookSlotUI extends JPanel implements DropTargetListener {
    private static final int SLOT_CAPACITY = 3;

    private int row, col;
    private List<BookUI> bookUIs;
    private DropTarget dropTarget;
    private boolean isHighlighted = false;
    private boolean isReturnBookHighlighted = false; //还书能有高亮状态
    private BookShelfGame mainWindow;
    private GameController gameController;
    private GameMode gameMode;
    private int bookSize;
    private int slotWidth;
    private int slotHeight;
    private boolean returnBookMode = false; // 还书模式状态

    public BookSlotUI(int row, int col, BookShelfGame mainWindow, GameController gameController,
                      GameMode gameMode, int bookSize, int slotWidth, int slotHeight) {
        this.row = row;
        this.col = col;
        this.mainWindow = mainWindow;
        this.gameController = gameController;
        this.gameMode = gameMode;
        this.bookSize = bookSize;
        this.slotWidth = slotWidth;
        this.slotHeight = slotHeight;
        this.bookUIs = new ArrayList<>();

        setLayout(new FlowLayout(FlowLayout.CENTER, 2, 2)); //减小内部间距

        setPreferredSize(new Dimension(slotWidth, slotHeight));
        setBorder(new LineBorder(new Color(200, 200, 200), 1)); //更细的边框
        setBackground(Color.WHITE);

        dropTarget = new DropTarget(this, this);

        //添加鼠标点击监听器用于还书
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (returnBookMode && gameController.canReturnBookTo(row, col)) {
                    mainWindow.handleReturnBook(row, col);
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                if (returnBookMode && gameController.canReturnBookTo(row, col)) {
                    isReturnBookHighlighted = true;
                    setBorder(new LineBorder(new Color(255, 152, 0), 3)); //橙色边框
                    setBackground(new Color(255, 243, 224)); //浅橙色背景
                    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (returnBookMode) {
                    isReturnBookHighlighted = false;
                    setBorder(new LineBorder(new Color(200, 200, 200), 1));
                    setBackground(Color.WHITE);
                    setCursor(Cursor.getDefaultCursor());
                    repaint();
                }
            }
        });
    }

    //设置还书模式
    public void setReturnBookMode(boolean returnBookMode) {
        this.returnBookMode = returnBookMode;
        if (!returnBookMode) {
            isReturnBookHighlighted = false;
            setBorder(new LineBorder(new Color(200, 200, 200), 1));
            setBackground(Color.WHITE);
            setCursor(Cursor.getDefaultCursor());
            repaint();
        }
    }

    public void updateBooks(BookSlot slot) {
        removeAll();
        bookUIs.clear();

        List<Book> books = slot.getBooks();
        for (int i = 0; i < books.size(); i++) {
            BookUI bookUI = new BookUI(books.get(i), row, col, i, bookSize);
            bookUIs.add(bookUI);
            add(bookUI);
        }

        while (getComponentCount() < SLOT_CAPACITY) {
            JPanel placeholder = new JPanel();
            placeholder.setPreferredSize(new Dimension(bookSize, bookSize));
            placeholder.setBackground(Color.WHITE);
            placeholder.setBorder(BorderFactory.createDashedBorder(Color.LIGHT_GRAY, 1, 2));
            add(placeholder);
        }

        revalidate();
        repaint();
    }

    @Override
    public void dragEnter(DropTargetDragEvent dtde) {
        if (canAcceptDrop(dtde) && !returnBookMode) { //还书模式下不接受拖拽
            isHighlighted = true;
            setBorder(new LineBorder(new Color(76, 175, 80), 2));
            setBackground(new Color(200, 255, 200));
            repaint();
        }
    }

    @Override
    public void dragExit(DropTargetEvent dte) {
        if (!returnBookMode) { //还书模式下不重置样式
            isHighlighted = false;
            setBorder(new LineBorder(new Color(200, 200, 200), 1));
            setBackground(Color.WHITE);
            repaint();
        }
    }

    @Override
    public void dragOver(DropTargetDragEvent dtde) {}

    @Override
    public void dropActionChanged(DropTargetDragEvent dtde) {}

    private boolean canAcceptDrop(DropTargetDragEvent dtde) {
        if (returnBookMode) return false; //还书模式下不接受拖拽

        try {
            if (dtde.getTransferable().isDataFlavorSupported(DataFlavor.stringFlavor)) {
                String data = (String) dtde.getTransferable().getTransferData(DataFlavor.stringFlavor);
                String[] parts = data.split(",");
                if (parts.length == 3) {
                    int sourceRow = Integer.parseInt(parts[0]);
                    int sourceCol = Integer.parseInt(parts[1]);
                    int bookIndex = Integer.parseInt(parts[2]);
                    return gameController.canMoveBook(sourceRow, sourceCol, bookIndex, row, col);
                }
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public void drop(DropTargetDropEvent dtde) {
        if (returnBookMode) { //还书模式下不处理拖拽放置
            dtde.rejectDrop();
            return;
        }

        isHighlighted = false;
        setBorder(new LineBorder(new Color(200, 200, 200), 1));
        setBackground(Color.WHITE);

        try {
            dtde.acceptDrop(DnDConstants.ACTION_MOVE);

            if (dtde.getTransferable().isDataFlavorSupported(DataFlavor.stringFlavor)) {
                String data = (String) dtde.getTransferable().getTransferData(DataFlavor.stringFlavor);
                String[] parts = data.split(",");

                if (parts.length == 3) {
                    int sourceRow = Integer.parseInt(parts[0]);
                    int sourceCol = Integer.parseInt(parts[1]);
                    int bookIndex = Integer.parseInt(parts[2]);

                    if (gameController.canMoveBook(sourceRow, sourceCol, bookIndex, row, col)) {
                        gameController.moveBook(sourceRow, sourceCol, bookIndex, row, col);
                        mainWindow.refreshDisplay();
                        dtde.dropComplete(true);
                    } else {
                        dtde.dropComplete(false);
                    }
                } else {
                    dtde.dropComplete(false);
                }
            } else {
                dtde.dropComplete(false);
            }
        } catch (Exception e) {
            dtde.dropComplete(false);
        }
    }
}