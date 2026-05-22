package com.gamecode.no2;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.awt.dnd.*;
import java.awt.image.BufferedImage;

//负责书籍的可视化和拖拽功能
public class BookUI extends JLabel implements DragGestureListener, DragSourceListener {
    private Book book;
    private int row, col, index;
    private DragSource dragSource;
    private int bookSize;

    public BookUI(Book book, int row, int col, int index, int bookSize) {
        this.book = book;
        this.row = row;
        this.col = col;
        this.index = index;
        this.bookSize = bookSize;

        ImageIcon bookIcon = createBookIcon(book.getColor());
        setIcon(bookIcon);
        setPreferredSize(new Dimension(bookSize, bookSize));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        dragSource = new DragSource();
        dragSource.createDefaultDragGestureRecognizer(this, DnDConstants.ACTION_MOVE, this);
    }

    private ImageIcon createBookIcon(BookColor color) {
        BufferedImage image = new BufferedImage(bookSize, bookSize, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_COLOR_RENDERING, RenderingHints.VALUE_COLOR_RENDER_QUALITY);

        Color baseColor = getSwingColor(color);
        Color lightColor = brighter(baseColor);
        Color darkColor = darker(baseColor);

        int margin = Math.max(2, bookSize / 16); //根据大小调整边距
        int spineWidth = Math.max(4, bookSize / 8); //根据大小调整书脊宽度

        GradientPaint gradient = new GradientPaint(0, 0, lightColor, bookSize, bookSize, darkColor);
        g2d.setPaint(gradient);
        g2d.fillRoundRect(margin, margin, bookSize-margin*2, bookSize-margin*2, 6, 6);

        //书脊
        g2d.setColor(darkColor);
        g2d.fillRoundRect(margin, margin, spineWidth, bookSize-margin*2, 4, 4);

        //书脊线条
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(1.0f));
        g2d.drawLine(margin + spineWidth/2, margin + 2, margin + spineWidth/2, bookSize-margin-2);

        //根据书籍大小调整标题
        if (bookSize >= 40) {
            g2d.setColor(Color.WHITE);
            int titleWidth = bookSize - spineWidth - margin*3;
            int titleHeight = Math.max(8, bookSize/5);
            g2d.fillRoundRect(margin + spineWidth + 3, margin + 3, titleWidth, titleHeight, 3, 3);

            //装饰线条
            g2d.setColor(darkColor);
            g2d.setStroke(new BasicStroke(0.5f));
            int lineCount = Math.max(1, bookSize/20);
            for (int i = 0; i < lineCount; i++) {
                int y = margin + titleHeight + 8 + i * (bookSize/15);
                if (y < bookSize - margin - 5) {
                    g2d.drawLine(margin + spineWidth + 5, y, bookSize - margin - 3, y);
                }
            }
        }

        //边框
        g2d.setColor(darkColor);
        g2d.setStroke(new BasicStroke(1));
        g2d.drawRoundRect(margin, margin, bookSize-margin*2, bookSize-margin*2, 6, 6);

        g2d.dispose();
        return new ImageIcon(image);
    }

    private Color getSwingColor(BookColor color) {
        switch (color) {
            case RED: return new Color(220, 50, 47);
            case GREEN: return new Color(133, 153, 0);
            case BLUE: return new Color(38, 139, 210);
            case YELLOW: return new Color(181, 137, 0);
            case PURPLE: return new Color(216, 154, 237);
            case ORANGE: return new Color(255, 102, 0);
            case PINK: return new Color(249, 205, 249);
            case CYAN: return new Color(0, 206, 209);
            case BROWN: return new Color(139, 69, 19);
            default: return Color.GRAY;
        }
    }

    private Color brighter(Color color) {
        float[] hsb = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);
        return Color.getHSBColor(hsb[0], hsb[1] * 0.7f, Math.min(1.0f, hsb[2] * 1.3f));
    }

    private Color darker(Color color) {
        float[] hsb = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);
        return Color.getHSBColor(hsb[0], Math.min(1.0f, hsb[1] * 1.2f), hsb[2] * 0.7f);
    }

    @Override
    public void dragGestureRecognized(DragGestureEvent dge) {
        String data = row + "," + col + "," + index;
        Transferable transferable = new StringSelection(data);

        BufferedImage dragImage = new BufferedImage(bookSize, bookSize, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = dragImage.createGraphics();
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
        g2d.drawImage(((ImageIcon) getIcon()).getImage(), 0, 0, null);
        g2d.dispose();

        dge.startDrag(DragSource.DefaultMoveDrop, dragImage, new Point(bookSize/2, bookSize/2), transferable, this);
    }

    @Override
    public void dragEnter(DragSourceDragEvent dsde) {}

    @Override
    public void dragOver(DragSourceDragEvent dsde) {}

    @Override
    public void dropActionChanged(DragSourceDragEvent dsde) {}

    @Override
    public void dragExit(DragSourceEvent dse) {}

    @Override
    public void dragDropEnd(DragSourceDropEvent dsde) {}
}