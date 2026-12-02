package com.codex.calculator;

import com.codex.calculator.ExpressionEvaluator.AngleUnit;
import com.codex.calculator.GameUI.ButtonStyle;
import com.codex.calculator.GameUI.DisplayPanel;
import com.codex.calculator.GameUI.GameButton;
import com.codex.calculator.GameUI.SpaceBackground;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

public final class ScientificCalculator extends JFrame {
    private final JTextField expression = createTextField(25, false);
    private final JTextField result = createTextField(38, true);
    private final GameButton angleButton = new GameButton("DEG", ButtonStyle.ACTION);
    private final JLabel modeStatus = new JLabel("DEGREE MODE");
    private final SpaceBackground background = new SpaceBackground();
    private AngleUnit angleUnit = AngleUnit.DEGREES;
    private String lastAnswer = "0";

    public ScientificCalculator() {
        super("NOVA · 科学计算器");
        configureWindow();
        background.add(createHeader(), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        center.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));
        center.add(createDisplayPanel(), BorderLayout.NORTH);
        center.add(createButtonPanel(), BorderLayout.CENTER);
        background.add(center, BorderLayout.CENTER);
        background.add(createFooter(), BorderLayout.SOUTH);
        setContentPane(background);
        installKeyboardShortcuts();
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent event) { background.stopAnimation(); }
        });
    }

    private void configureWindow() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(740, 780));
        setSize(790, 850);
        setLocationRelativeTo(null);
    }

    private JPanel createHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 28, 14, 28));

        JPanel titleGroup = new JPanel();
        titleGroup.setOpaque(false);
        titleGroup.setLayout(new BoxLayout(titleGroup, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("N O V A  //  科学计算器");
        title.setForeground(GameUI.CYAN);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 25));
        JLabel subtitle = new JLabel("SCI-FI COMPUTATION TERMINAL  •  CORE v2.0");
        subtitle.setForeground(GameUI.MUTED);
        subtitle.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        titleGroup.add(title);
        titleGroup.add(Box.createVerticalStrut(4));
        titleGroup.add(subtitle);

        JLabel online = new JLabel("●  SYSTEM ONLINE");
        online.setForeground(new Color(94, 255, 179));
        online.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
        panel.add(titleGroup, BorderLayout.WEST);
        panel.add(online, BorderLayout.EAST);
        return panel;
    }

    private JPanel createDisplayPanel() {
        DisplayPanel panel = new DisplayPanel();
        panel.setLayout(new GridBagLayout());

        JLabel inputLabel = createDisplayLabel("EXPRESSION / 输入");
        JLabel outputLabel = createDisplayLabel("CALCULATED OUTPUT / 结果");
        result.setText("0");
        expression.setToolTipText("输入表达式，按 Enter 计算");
        expression.addActionListener(event -> calculate());

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.WEST;
        panel.add(inputLabel, constraints);
        constraints.gridy = 1;
        constraints.insets = new Insets(3, 0, 5, 0);
        panel.add(expression, constraints);
        constraints.gridy = 2;
        constraints.insets = new Insets(2, 0, 0, 0);
        panel.add(outputLabel, constraints);
        constraints.gridy = 3;
        constraints.insets = new Insets(0, 0, 0, 0);
        panel.add(result, constraints);
        return panel;
    }

    private JLabel createDisplayLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(GameUI.MUTED);
        label.setFont(new Font(Font.MONOSPACED, Font.BOLD, 11));
        return label;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new GridLayout(7, 6, 10, 10));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(8, 2, 12, 2));
        String[][] labels = {
            {"DEG", "(", ")", "C", "⌫", "="},
            {"sin", "cos", "tan", "π", "e", "^"},
            {"asin", "acos", "atan", "ln", "log", "√"},
            {"7", "8", "9", "÷", "mod", "x!"},
            {"4", "5", "6", "×", "1/x", "x²"},
            {"1", "2", "3", "−", "exp", "|x|"},
            {"0", ".", "+", "ANS", "±", "复制"}
        };
        for (String[] row : labels) {
            for (String label : row) panel.add(createButton(label));
        }
        return panel;
    }

    private GameButton createButton(String label) {
        GameButton button = label.equals("DEG") ? angleButton : new GameButton(label, styleFor(label));
        button.addActionListener(event -> handleButton(label));
        button.setToolTipText(tooltipFor(label));
        return button;
    }

    private ButtonStyle styleFor(String label) {
        if (label.equals("=")) return ButtonStyle.EQUALS;
        if (label.equals("C") || label.equals("⌫")) return ButtonStyle.DANGER;
        if (label.matches("[0-9.]+") || label.equals("ANS") || label.equals("±")) return ButtonStyle.NUMBER;
        if (label.matches("[÷×−+^]") || label.equals("mod")) return ButtonStyle.OPERATOR;
        return ButtonStyle.FUNCTION;
    }

    private String tooltipFor(String label) {
        return switch (label) {
            case "DEG" -> "点击切换角度制 / 弧度制";
            case "mod" -> "取余运算，例如 10 mod 3 = 1";
            case "ANS" -> "插入上一次计算结果";
            case "C" -> "清空（Esc）";
            case "⌫" -> "删除一个字符";
            case "=" -> "计算（Enter）";
            default -> label;
        };
    }

    private JPanel createFooter() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 30, 17, 30));
        modeStatus.setForeground(GameUI.CYAN);
        modeStatus.setFont(new Font(Font.MONOSPACED, Font.BOLD, 11));
        JLabel build = new JLabel("JAVA 17  //  RENDERER: JAVA2D  //  READY");
        build.setForeground(GameUI.MUTED);
        build.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 10));
        panel.add(modeStatus, BorderLayout.WEST);
        panel.add(build, BorderLayout.EAST);
        return panel;
    }

    private static JTextField createTextField(int fontSize, boolean bold) {
        JTextField field = new JTextField();
        field.setOpaque(false);
        field.setBorder(BorderFactory.createEmptyBorder());
        field.setForeground(bold ? GameUI.CYAN : GameUI.TEXT);
        field.setCaretColor(GameUI.CYAN);
        field.setSelectedTextColor(new Color(3, 14, 29));
        field.setSelectionColor(GameUI.CYAN);
        field.setHorizontalAlignment(SwingConstants.RIGHT);
        field.setFont(new Font(Font.MONOSPACED, bold ? Font.BOLD : Font.PLAIN, fontSize));
        field.setPreferredSize(new Dimension(100, bold ? 62 : 45));
        field.setEditable(!bold);
        return field;
    }

    private void handleButton(String label) {
        switch (label) {
            case "C" -> clear();
            case "⌫" -> backspace();
            case "=" -> calculate();
            case "DEG", "RAD" -> toggleAngleUnit();
            case "÷" -> insert("/");
            case "×" -> insert("*");
            case "−" -> insert("-");
            case "mod" -> insert("%");
            case "x!" -> insert("!");
            case "x²" -> insert("^2");
            case "√" -> insert("sqrt(");
            case "|x|" -> insert("abs(");
            case "1/x" -> insert("1/(");
            case "sin", "cos", "tan", "asin", "acos", "atan", "ln", "log", "exp" -> insert(label + "(");
            case "ANS" -> insert(lastAnswer);
            case "±" -> negateExpression();
            case "复制" -> copyResult();
            default -> insert(label);
        }
    }

    private void insert(String text) {
        expression.replaceSelection(text);
        expression.requestFocusInWindow();
    }

    private void clear() {
        expression.setText("");
        result.setText("0");
        result.setForeground(GameUI.CYAN);
        expression.requestFocusInWindow();
    }

    private void backspace() {
        int caret = expression.getCaretPosition();
        int start = expression.getSelectionStart();
        int end = expression.getSelectionEnd();
        if (start != end) {
            expression.replaceSelection("");
        } else if (caret > 0) {
            expression.setText(expression.getText().substring(0, caret - 1) + expression.getText().substring(caret));
            expression.setCaretPosition(caret - 1);
        }
        expression.requestFocusInWindow();
    }

    private void toggleAngleUnit() {
        angleUnit = angleUnit == AngleUnit.DEGREES ? AngleUnit.RADIANS : AngleUnit.DEGREES;
        boolean degrees = angleUnit == AngleUnit.DEGREES;
        angleButton.setText(degrees ? "DEG" : "RAD");
        angleButton.setToolTipText(degrees ? "当前：角度制" : "当前：弧度制");
        modeStatus.setText(degrees ? "DEGREE MODE" : "RADIAN MODE");
    }

    private void negateExpression() {
        String text = expression.getText().trim();
        if (text.isEmpty()) insert("-");
        else if (text.startsWith("-(") && text.endsWith(")")) expression.setText(text.substring(2, text.length() - 1));
        else expression.setText("-(" + text + ")");
        expression.requestFocusInWindow();
    }

    private void calculate() {
        try {
            double value = ExpressionEvaluator.evaluate(expression.getText(), angleUnit);
            lastAnswer = format(value);
            result.setText(lastAnswer);
            result.setForeground(GameUI.CYAN);
        } catch (RuntimeException ex) {
            result.setText("ERROR // " + ex.getMessage());
            result.setForeground(new Color(255, 91, 135));
        }
        expression.requestFocusInWindow();
    }

    private void copyResult() {
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(result.getText()), null);
        expression.requestFocusInWindow();
    }

    private void installKeyboardShortcuts() {
        getRootPane().getInputMap(JPanel.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "clear");
        getRootPane().getActionMap().put("clear", new javax.swing.AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent event) { clear(); }
        });
    }

    private static String format(double value) {
        if (value == 0.0) return "0";
        BigDecimal rounded = BigDecimal.valueOf(value)
            .round(new MathContext(14, RoundingMode.HALF_UP))
            .stripTrailingZeros();
        double magnitude = Math.abs(value);
        return magnitude >= 1e12 || magnitude < 1e-9 ? rounded.toString() : rounded.toPlainString();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Custom Java2D painting keeps the interface consistent either way.
            }
            new ScientificCalculator().setVisible(true);
        });
    }
}
