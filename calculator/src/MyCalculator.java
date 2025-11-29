import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MyCalculator extends JFrame implements ActionListener {

    private JLabel historyLabel;
    private JLabel displayLabel;

    private final CalculatorModel model = new CalculatorModel();

    public MyCalculator() {
        initUI();
    }

    private void initUI() {
        setTitle("计算器");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(360, 560);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(new EmptyBorder(10, 10, 10, 10));
        root.setBackground(new Color(24, 24, 24));

        historyLabel = new JLabel("", SwingConstants.RIGHT);
        historyLabel.setForeground(new Color(180, 180, 180));
        historyLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        displayLabel = new JLabel("0", SwingConstants.RIGHT);
        displayLabel.setForeground(Color.WHITE);
        displayLabel.setFont(new Font("Segoe UI", Font.PLAIN, 40));

        JPanel displayPanel = new JPanel(new BorderLayout());
        displayPanel.setOpaque(false);
        displayPanel.setBorder(new EmptyBorder(10, 10, 20, 10));
        displayPanel.add(historyLabel, BorderLayout.NORTH);
        displayPanel.add(displayLabel, BorderLayout.SOUTH);

        JPanel memoryPanel = new JPanel(new GridLayout(1, 5, 6, 0));
        memoryPanel.setOpaque(false);
        addMemoryButton(memoryPanel, "MC");
        addMemoryButton(memoryPanel, "MR");
        addMemoryButton(memoryPanel, "M+");
        addMemoryButton(memoryPanel, "M-");
        addMemoryButton(memoryPanel, "MS");

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.add(displayPanel, BorderLayout.NORTH);
        topPanel.add(memoryPanel, BorderLayout.SOUTH);

        JPanel buttonPanel = new JPanel(new GridLayout(6, 4, 6, 6));
        buttonPanel.setOpaque(false);

        addMainButton(buttonPanel, "%", ButtonType.OP);
        addMainButton(buttonPanel, "CE", ButtonType.OP);
        addMainButton(buttonPanel, "C", ButtonType.OP);
        addMainButton(buttonPanel, "⌫", ButtonType.OP);

        addMainButton(buttonPanel, "1/x", ButtonType.OP);
        addMainButton(buttonPanel, "x²", ButtonType.OP);
        addMainButton(buttonPanel, "√", ButtonType.OP);
        addMainButton(buttonPanel, "÷", ButtonType.OP);

        addMainButton(buttonPanel, "7", ButtonType.NUMBER);
        addMainButton(buttonPanel, "8", ButtonType.NUMBER);
        addMainButton(buttonPanel, "9", ButtonType.NUMBER);
        addMainButton(buttonPanel, "×", ButtonType.OP);

        addMainButton(buttonPanel, "4", ButtonType.NUMBER);
        addMainButton(buttonPanel, "5", ButtonType.NUMBER);
        addMainButton(buttonPanel, "6", ButtonType.NUMBER);
        addMainButton(buttonPanel, "−", ButtonType.OP);

        addMainButton(buttonPanel, "1", ButtonType.NUMBER);
        addMainButton(buttonPanel, "2", ButtonType.NUMBER);
        addMainButton(buttonPanel, "3", ButtonType.NUMBER);
        addMainButton(buttonPanel, "+", ButtonType.OP);

        addMainButton(buttonPanel, "±", ButtonType.OP);
        addMainButton(buttonPanel, "0", ButtonType.NUMBER);
        addMainButton(buttonPanel, ".", ButtonType.NUMBER);
        addMainButton(buttonPanel, "=", ButtonType.EQUAL);

        root.add(topPanel, BorderLayout.NORTH);
        root.add(buttonPanel, BorderLayout.CENTER);

        setContentPane(root);
        setVisible(true);
    }

    private enum ButtonType { NUMBER, OP, EQUAL, MEMORY }

    private JButton createButton(String text, ButtonType type) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        btn.setFocusPainted(false);

        Color numBg = new Color(70, 70, 70);
        Color opBg  = new Color(55, 55, 55);
        Color memBg = new Color(45, 45, 45);
        Color eqBg  = new Color(0, 170, 255);

        switch (type) {
            case NUMBER -> {
                btn.setBackground(numBg);
                btn.setForeground(Color.WHITE);
            }
            case OP -> {
                btn.setBackground(opBg);
                btn.setForeground(Color.WHITE);
            }
            case MEMORY -> {
                btn.setBackground(memBg);
                btn.setForeground(new Color(220, 220, 220));
                btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            }
            case EQUAL -> {
                btn.setBackground(eqBg);
                btn.setForeground(Color.BLACK);
                btn.setFont(new Font("Segoe UI", Font.BOLD, 20));
            }
        }

        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorder(BorderFactory.createLineBorder(new Color(40, 40, 40)));
        btn.addActionListener(this);
        return btn;
    }

    private void addMainButton(JPanel panel, String text, ButtonType type) {
        panel.add(createButton(text, type));
    }

    private void addMemoryButton(JPanel panel, String text) {
        panel.add(createButton(text, ButtonType.MEMORY));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        if (cmd.length() == 1 && cmd.charAt(0) >= '0' && cmd.charAt(0) <= '9') {
            model.pressDigit(cmd.charAt(0));
        } else if (".".equals(cmd)) {
            model.pressDot();
        } else if ("±".equals(cmd)) {
            model.pressSign();
        } else if ("+".equals(cmd) || "−".equals(cmd) || "×".equals(cmd) || "÷".equals(cmd)) {
            model.pressOperator(cmd);
        } else {
            switch (cmd) {
                case "=" -> model.pressEqual();
                case "C" -> model.pressC();
                case "CE" -> model.pressCE();
                case "⌫" -> model.pressBackspace();
                case "1/x" -> model.pressUnary("reciprocal");
                case "x²" -> model.pressUnary("square");
                case "√" -> model.pressUnary("sqrt");
                case "%" -> model.pressPercent();
                case "MC" -> model.pressMC();
                case "MR" -> model.pressMR();
                case "M+" -> model.pressMPlus();
                case "M-" -> model.pressMMinus();
                case "MS" -> model.pressMS();
                default -> {}
            }
        }

        historyLabel.setText(model.getHistoryText());
        displayLabel.setText(model.getDisplayText());
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(MyCalculator::new);
    }
}