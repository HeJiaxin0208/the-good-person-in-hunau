package com.gamecode.no3.gui;

import javax.swing.*;
import java.awt.*;
import com.gamecode.no3.controller.GameController;

public class GameFrame extends JFrame {
    private static final int Width = 120;
    private static final int Height = 200;
    private static final int Grid_Size = 400; // 适当调整大小以适应5x5网格
    private static final Color BeiJing_Color = new Color(173, 216, 230); // 淡蓝色
    private GridPanel Grid_Panel;
    public GameFrame(GameController controller) {
        setTitle("社团活动ing");
        setSize(Grid_Size + 2 * Width, Grid_Size + 2 * Height);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        // 设置背景颜色为淡黄色
        getContentPane().setBackground(BeiJing_Color);
        Grid_Panel = new GridPanel(controller);
        HintPanel Hint_Panel = new HintPanel(controller);
        MarkSelectorPanel Label_Panel = new MarkSelectorPanel(controller);
        JPanel Panel = new JPanel(new GridBagLayout());
        Panel.setOpaque(false);
        GridBagConstraints place = new GridBagConstraints();
        place.fill = GridBagConstraints.BOTH;
        place.insets = new Insets(5, 5, 1, 5);
        place.gridx = 1;
        place.gridy = 0;
        Panel.add(Hint_Panel.getColHintPanel(), place);
        place.insets = new Insets(5, 5, 5, 5);
        place.gridx = 0;
        place.gridy = 1;
        Panel.add(Hint_Panel.getRowHintPanel(), place);
        place.gridx = 1;
        place.gridy = 1;
        Panel.add(Grid_Panel, place);
        place.gridx = 0;
        place.gridy = 0;
        Panel.add(Label_Panel, place);
        add(Panel, BorderLayout.CENTER);
        setLocationRelativeTo(null);
        setResizable(false);
        setVisible(true);
    }
    public GridPanel Get_Grid_Panel() {
        return Grid_Panel;
    }
}