package com.gamecode.no3;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import com.gamecode.no3.controller.GameController;
import com.gamecode.no3.gui.GameFrame;
import com.gamecode.main.MainGameWindow;

public class test extends JFrame {
    private MainGameWindow mainWindow;
    // 定义各个界面的背景图片
    private Image yy, background1, background2, background3, background4;
    // 定义各个界面
    private JPanel PanelYY, Panel1, Panel2, Panel3, Panel4, Panel5;
    // 按钮颜色
    private static final Color Button_Color = new Color(255, 255, 220); // 浅黄色
    // 窗口尺寸常量
    private static final int width = 640;
    private static final int height = 800;

    public test(MainGameWindow mainWindow) {
        this.mainWindow = mainWindow;
        // 设置窗口标题
        setTitle("社团活动ing");
        // 设置窗口大小
        setSize(width, height);
        // 设置关闭操作
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 将CardLayout应用到内容面板
        getContentPane().setLayout(new CardLayout());

        // 加载背景图片
        Bei_Jing();
        // 初始化新增的YY界面
        init_PanelYY();
        // 初始化各个界面
        init_Panel1();
        init_Panel2();
        init_Panel3();
        init_Panel4();
        init_Panel5();
        // 添加所有界面到内容面板
        getContentPane().add(PanelYY, "yy");
        getContentPane().add(Panel1, "start");
        getContentPane().add(Panel2, "step1");
        getContentPane().add(Panel3, "step2");
        getContentPane().add(Panel4, "step3");
        getContentPane().add(Panel5, "end");
        // 显示第一个界面
        Show_Panel("yy");
        // 设置窗口居中显示
        setLocationRelativeTo(null);
        // 设置窗口可见
        setVisible(true);
    }

    // 加载背景图片
    private void Bei_Jing() {
        try {
            // 加载背景图片
            yy = ImageIO.read(new File("D:\\我的\\课设代码-终极不改版\\课设代码\\src\\com\\gamecode\\no3\\yy.jpg"));
            background1 = ImageIO.read(new File("D:\\我的\\课设代码-终极不改版\\课设代码\\src\\com\\gamecode\\no3\\beij.jpg"));
            background2 = ImageIO.read(new File("D:\\我的\\课设代码-终极不改版\\课设代码\\src\\com\\gamecode\\no3\\step1.jpg"));
            background3 = ImageIO.read(new File("D:\\我的\\课设代码-终极不改版\\课设代码\\src\\com\\gamecode\\no3\\step2.jpg"));
            background4 = ImageIO.read(new File("D:\\我的\\课设代码-终极不改版\\课设代码\\src\\com\\gamecode\\no3\\step3.jpg"));
        } catch (IOException e) {
            e.printStackTrace();
            // 如果图片加载失败，可以使用默认背景
            JOptionPane.showMessageDialog(this, "背景图片加载失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    // 初始化新增的YY界面
    private void init_PanelYY() {
        PanelYY = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // 使用第一张背景图或自定义背景图
                if (yy != null) {
                    g.drawImage(yy, 0, 0, getWidth(), getHeight(), this);
                }
            }
        };
        PanelYY.setLayout(null);

        // 添加"进入社团活动"按钮
        JButton enterButton = new JButton("进入社团活动");
        enterButton.setFont(new Font("宋体", Font.BOLD, 24));
        enterButton.setBackground(Button_Color);
        enterButton.setFocusPainted(false);
        // 将按钮放置在界面中央
        enterButton.setBounds(170, 370, 300, 60);
        enterButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Show_Panel("start");
            }
        });
        PanelYY.add(enterButton);
    }

    // 初始化第一个界面
    private void init_Panel1() {
        Panel1 = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (background1 != null) {
                    g.drawImage(background1, 0, 0, getWidth(), getHeight(), this);
                }
            }
        };
        Panel1.setLayout(null);
        // 添加文本
        JLabel text1 = new JLabel("在游戏正式开始之前");
        text1.setFont(new Font("宋体", Font.BOLD, 24));
        text1.setForeground(Color.BLACK);
        text1.setHorizontalAlignment(JLabel.CENTER);
        text1.setBounds(0, 200, width, 50);
        Panel1.add(text1);
        JLabel text2 = new JLabel("我们先来了解一下游戏规则吧");
        text2.setFont(new Font("宋体", Font.BOLD, 24));
        text2.setForeground(Color.BLACK);
        text2.setHorizontalAlignment(JLabel.CENTER);
        text2.setBounds(0, 260, width, 50);
        Panel1.add(text2);
        // 添加"了解规则"按钮
        JButton Rule_Button = new JButton("了解规则");
        Rule_Button.setFont(new Font("宋体", Font.BOLD, 20));
        Rule_Button.setBackground(Button_Color);
        Rule_Button.setFocusPainted(false);
        Rule_Button.setBounds(220, 350, 200, 50);
        Rule_Button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Show_Panel("step1");
            }
        });
        Panel1.add(Rule_Button);

        // 添加"跳过了解"按钮
        JButton Skip_Button = new JButton("跳过了解");
        Skip_Button.setFont(new Font("宋体", Font.BOLD, 20));
        Skip_Button.setBackground(Button_Color);
        Skip_Button.setFocusPainted(false);
        Skip_Button.setBounds(220, 430, 200, 50);
        Skip_Button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Show_Panel("end");
            }
        });
        Panel1.add(Skip_Button);
    }

    // 初始化步骤1界面
    private void init_Panel2() {
        Panel2 = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (background2 != null) {
                    g.drawImage(background2, 0, 0, getWidth(), getHeight(), this);
                }
            }
        };
        Panel2.setLayout(null);
        // 添加"下一步"按钮 - 位置向上调整20像素
        JButton Next_Button = new JButton("下一步");
        Next_Button.setFont(new Font("宋体", Font.BOLD, 18));
        Next_Button.setBackground(Button_Color);
        Next_Button.setFocusPainted(false);
        Next_Button.setBounds(520, 10, 100, 40);  // 原y坐标50改为30
        Next_Button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Show_Panel("step2");
            }
        });
        Panel2.add(Next_Button);
    }

    // 初始化步骤2界面
    private void init_Panel3() {
        Panel3 = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (background3 != null) {
                    g.drawImage(background3, 0, 0, getWidth(), getHeight(), this);
                }
            }
        };
        Panel3.setLayout(null);
        // 添加"下一步"按钮 - 位置向上调整20像素
        JButton Next_Button = new JButton("下一步");
        Next_Button.setFont(new Font("宋体", Font.BOLD, 18));
        Next_Button.setBackground(Button_Color);
        Next_Button.setFocusPainted(false);
        Next_Button.setBounds(520, 10, 100, 40);  // 原y坐标50改为30
        Next_Button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Show_Panel("step3");
            }
        });
        Panel3.add(Next_Button);
    }

    // 初始化步骤3界面
    private void init_Panel4() {
        Panel4 = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (background4 != null) {
                    g.drawImage(background4, 0, 0, getWidth(), getHeight(), this);
                }
            }
        };
        Panel4.setLayout(null);
        // 添加"下一步"按钮 - 位置向上调整20像素
        JButton Next_Button = new JButton("下一步");
        Next_Button.setFont(new Font("宋体", Font.BOLD, 18));
        Next_Button.setBackground(Button_Color);
        Next_Button.setFocusPainted(false);
        Next_Button.setBounds(520, 10, 100, 40);  // 原y坐标50改为30
        Next_Button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Show_Panel("end");
            }
        });
        Panel4.add(Next_Button);
    }

    // 初始化最终界面
    private void init_Panel5() {
        Panel5 = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (background1 != null) {
                    g.drawImage(background1, 0, 0, getWidth(), getHeight(), this);
                }
            }
        };
        Panel5.setLayout(null);
        // 添加提示文字
        JLabel text = new JLabel("恭喜你，已经充分了解游戏规则了");
        text.setFont(new Font("宋体", Font.BOLD, 24));
        text.setForeground(Color.BLACK);
        text.setHorizontalAlignment(JLabel.CENTER);
        text.setBounds(0, 300, width, 50);
        Panel5.add(text);
        // 添加"正式开始游戏"按钮
        JButton Start_Button = new JButton("正式开始游戏");
        Start_Button.setFont(new Font("宋体", Font.BOLD, 20));
        Start_Button.setBackground(Button_Color);
        Start_Button.setFocusPainted(false);
        Start_Button.setBounds(220, 430, 200, 50);
        Start_Button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // 启动游戏
                SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        // 启动游戏前确保没有重复启动
                        // 创建游戏控制器，传递主窗口引用
                        GameController controller = new GameController(mainWindow);
                        // 创建游戏窗口（传递主窗口引用）
                        GameFrame gameFrame = new GameFrame(controller);
                        // 将GridPanel和GameFrame设置到控制器中
                        controller.Set_Panel(gameFrame.Get_Grid_Panel());
                        //controller.setGameFrame(gameFrame);
                    }
                });
                // 关闭当前窗口
                dispose();
            }
        });
        Panel5.add(Start_Button);
        // 添加"重新了解规则"按钮
        JButton Rerule_Button = new JButton("重新了解规则");
        Rerule_Button.setFont(new Font("宋体", Font.BOLD, 20));
        Rerule_Button.setBackground(Button_Color);
        Rerule_Button.setFocusPainted(false);
        Rerule_Button.setBounds(220, 480, 200, 50);
        Rerule_Button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Show_Panel("step1");
            }
        });
        Panel5.add(Rerule_Button);
    }

    // 显示指定界面
    private void Show_Panel(String name) {
        CardLayout cardLayout = (CardLayout) getContentPane().getLayout();
        cardLayout.show(getContentPane(), name);
    }
}
