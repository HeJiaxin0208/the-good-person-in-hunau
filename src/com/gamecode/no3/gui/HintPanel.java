package com.gamecode.no3.gui;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import com.gamecode.no3.controller.GameController;
import com.gamecode.no3.model.Hint;

public class HintPanel {
    private static final int n = 5;
    private JPanel Lie_Hint_Panel;
    private JPanel Hang_Hint_Panel;
    public HintPanel(GameController controller) {
        // 创建列提示面板（上方）
        Lie_Hint_Panel = new JPanel(new GridLayout(1, n));
        Lie_Hint_Panel.setOpaque(false);
        for (int j = 0; j < controller.getCols(); j++) {
            List<Integer> Lie_Hint = controller.getHintsForColumn(j);
            List<Hint> colHintObjects = controller.getColHints().get(j);
            JPanel Solo_Hint_Panel = new JPanel(new GridLayout(n, 1));
            Solo_Hint_Panel.setOpaque(false);
            for (int k = 0; k < n; k++) {
                JLabel hintLabel;
                int hintIndex = k;
                if (hintIndex < Lie_Hint.size()) {
                    hintLabel = new JLabel(String.valueOf(Lie_Hint.get(hintIndex)), JLabel.CENTER);
                    Hint hint = new Hint(Lie_Hint.get(hintIndex), hintLabel);
                    colHintObjects.add(hint);
                } else {
                    hintLabel = new JLabel("", JLabel.CENTER);
                }
                hintLabel.setOpaque(false);
                Solo_Hint_Panel.add(hintLabel);
            }
            Lie_Hint_Panel.add(Solo_Hint_Panel);
        }
        // 创建行提示面板（左侧）
        Hang_Hint_Panel = new JPanel(new GridLayout(controller.getRows(), 1, 0, 10));
        Hang_Hint_Panel.setOpaque(false);
        for (int i = 0; i < controller.getRows(); i++) {
            List<Integer> rowHintsValues = controller.getHintsForRow(i);
            List<Hint> rowHintObjects = controller.getRowHints().get(i);
            JPanel singleRowHintPanel = new JPanel(new GridLayout(1, n));
            singleRowHintPanel.setOpaque(false);
            for (int k = 0; k < n; k++) {
                JLabel Hint_Label;
                int hintIndex = k;
                if (hintIndex < rowHintsValues.size()) {
                    Hint_Label = new JLabel(String.valueOf(rowHintsValues.get(hintIndex)), JLabel.CENTER);
                    Hint hint = new Hint(rowHintsValues.get(hintIndex), Hint_Label);
                    rowHintObjects.add(hint);
                } else {
                    Hint_Label = new JLabel("", JLabel.CENTER);
                }
                Hint_Label.setOpaque(false);
                singleRowHintPanel.add(Hint_Label);
            }
            Hang_Hint_Panel.add(singleRowHintPanel);
        }
        controller.relevance();
    }
    public JPanel getColHintPanel() {
        return Lie_Hint_Panel;
    }
    public JPanel getRowHintPanel() {
        return Hang_Hint_Panel;
    }
}