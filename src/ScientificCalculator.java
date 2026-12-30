import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;

public class ScientificCalculator extends JFrame {

    // ── Display ──────────────────────────────────────────────────────────────
    private JTextField displayField;
    private JLabel     expressionLabel;

    // ── State ─────────────────────────────────────────────────────────────────
    private String  currentInput   = "0";
    private double  storedValue    = 0;
    private String  pendingOp      = null;
    private boolean newInput       = true;
    private boolean isDegrees      = true;
    private boolean isInverse      = false;
    private double  memory         = 0;
    private String  expression     = "";

    private static final DecimalFormat FMT = new DecimalFormat("#.##########");

    // ── Colors ────────────────────────────────────────────────────────────────
    private static final Color BG          = new Color(18, 18, 30);
    private static final Color DISPLAY_BG  = new Color(10, 10, 20);
    private static final Color BTN_DARK    = new Color(30, 30, 50);
    private static final Color BTN_MID     = new Color(45, 45, 75);
    private static final Color BTN_BLUE    = new Color(25, 60, 140);
    private static final Color BTN_ORANGE  = new Color(200, 90, 20);
    private static final Color BTN_GREEN   = new Color(20, 130, 80);
    private static final Color BTN_RED     = new Color(160, 30, 30);
    private static final Color TEXT_WHITE  = new Color(240, 240, 255);
    private static final Color TEXT_BLUE   = new Color(120, 170, 255);
    private static final Color TEXT_ORANGE = new Color(255, 160, 60);

    // ═════════════════════════════════════════════════════════════════════════
    public ScientificCalculator() {
        super("Scientific Calculator");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        buildUI();
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ── Build the full UI ─────────────────────────────────────────────────────
    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(14, 14, 14, 14));

        root.add(buildDisplay(), BorderLayout.NORTH);
        root.add(buildKeypad(),  BorderLayout.CENTER);

        setContentPane(root);
    }

    // ── Display panel ─────────────────────────────────────────────────────────
    private JPanel buildDisplay() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(DISPLAY_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(50, 50, 90), 1, true),
                new EmptyBorder(8, 12, 8, 12)
        ));
        panel.setPreferredSize(new Dimension(460, 90));

        // Top: expression / mode row
        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setBackground(DISPLAY_BG);

        expressionLabel = new JLabel(" ");
        expressionLabel.setFont(new Font("Monospaced", Font.PLAIN, 11));
        expressionLabel.setForeground(new Color(120, 120, 180));
        expressionLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        topRow.add(expressionLabel, BorderLayout.CENTER);

        // Mode indicator (DEG / RAD)
        JLabel modeLabel = new JLabel("DEG") {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
            }
        };
        modeLabel.setName("modeLabel");
        modeLabel.setFont(new Font("SansSerif", Font.BOLD, 10));
        modeLabel.setForeground(TEXT_ORANGE);
        modeLabel.setBorder(new EmptyBorder(0, 0, 0, 4));
        topRow.add(modeLabel, BorderLayout.EAST);

        panel.add(topRow, BorderLayout.NORTH);

        // Main number display
        displayField = new JTextField("0");
        displayField.setEditable(false);
        displayField.setBackground(DISPLAY_BG);
        displayField.setForeground(TEXT_WHITE);
        displayField.setFont(new Font("Monospaced", Font.BOLD, 36));
        displayField.setBorder(null);
        displayField.setHorizontalAlignment(JTextField.RIGHT);
        panel.add(displayField, BorderLayout.CENTER);

        // Store modeLabel ref for updates
        panel.putClientProperty("modeLabel", modeLabel);
        displayField.putClientProperty("panel", panel);

        return panel;
    }

    // ── Button grid ───────────────────────────────────────────────────────────
    private JPanel buildKeypad() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(10, 0, 0, 0));

        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.insets = new Insets(3, 3, 3, 3);
        c.weightx = 1; c.weighty = 1;

        // Row 0: Mode toggles + memory
        addBtn(panel, c, "DEG/RAD", 0, 0, BTN_ORANGE,   TEXT_WHITE,  "mode");
        addBtn(panel, c, "INV",     1, 0, BTN_MID,      TEXT_ORANGE, "inv");
        addBtn(panel, c, "MC",      2, 0, BTN_DARK,     TEXT_BLUE,   "mc");
        addBtn(panel, c, "MR",      3, 0, BTN_DARK,     TEXT_BLUE,   "mr");
        addBtn(panel, c, "MS",      4, 0, BTN_DARK,     TEXT_BLUE,   "ms");
        addBtn(panel, c, "M+",      5, 0, BTN_DARK,     TEXT_BLUE,   "m+");

        // Row 1: Trig
        addBtn(panel, c, "sin",  0, 1, BTN_BLUE,  TEXT_WHITE, "sin");
        addBtn(panel, c, "cos",  1, 1, BTN_BLUE,  TEXT_WHITE, "cos");
        addBtn(panel, c, "tan",  2, 1, BTN_BLUE,  TEXT_WHITE, "tan");
        addBtn(panel, c, "π",    3, 1, BTN_MID,   TEXT_WHITE, "pi");
        addBtn(panel, c, "e",    4, 1, BTN_MID,   TEXT_WHITE, "e");
        addBtn(panel, c, "(",    5, 1, BTN_MID,   TEXT_WHITE, "(");

        // Row 2: Powers / log
        addBtn(panel, c, "x²",    0, 2, BTN_BLUE,  TEXT_WHITE, "sq");
        addBtn(panel, c, "x³",    1, 2, BTN_BLUE,  TEXT_WHITE, "cube");
        addBtn(panel, c, "xʸ",    2, 2, BTN_BLUE,  TEXT_WHITE, "pow");
        addBtn(panel, c, "√x",    3, 2, BTN_BLUE,  TEXT_WHITE, "sqrt");
        addBtn(panel, c, "∛x",    4, 2, BTN_BLUE,  TEXT_WHITE, "cbrt");
        addBtn(panel, c, ")",     5, 2, BTN_MID,   TEXT_WHITE, ")");

        // Row 3: Log / misc
        addBtn(panel, c, "log",  0, 3, BTN_BLUE,  TEXT_WHITE, "log");
        addBtn(panel, c, "ln",   1, 3, BTN_BLUE,  TEXT_WHITE, "ln");
        addBtn(panel, c, "eˣ",   2, 3, BTN_BLUE,  TEXT_WHITE, "exp");
        addBtn(panel, c, "10ˣ",  3, 3, BTN_BLUE,  TEXT_WHITE, "10x");
        addBtn(panel, c, "1/x",  4, 3, BTN_BLUE,  TEXT_WHITE, "inv_x");
        addBtn(panel, c, "n!",   5, 3, BTN_BLUE,  TEXT_WHITE, "fact");

        // Row 4: Clear / sign / percent / divide
        addBtn(panel, c, "AC",   0, 4, BTN_RED,    TEXT_WHITE, "ac");
        addBtn(panel, c, "CE",   1, 4, BTN_ORANGE, TEXT_WHITE, "ce");
        addBtn(panel, c, "+/-",  2, 4, BTN_MID,    TEXT_WHITE, "neg");
        addBtn(panel, c, "%",    3, 4, BTN_MID,    TEXT_WHITE, "%");
        addBtn(panel, c, "⌫",    4, 4, BTN_ORANGE, TEXT_WHITE, "del");
        addBtn(panel, c, "÷",    5, 4, BTN_ORANGE, TEXT_WHITE, "/");

        // Row 5: 7 8 9 ×
        addBtn(panel, c, "7",  0, 5, BTN_DARK, TEXT_WHITE, "7");
        addBtn(panel, c, "8",  1, 5, BTN_DARK, TEXT_WHITE, "8");
        addBtn(panel, c, "9",  2, 5, BTN_DARK, TEXT_WHITE, "9");
        addBtn(panel, c, "×",  3, 5, BTN_ORANGE, TEXT_WHITE, "*");
        addBtn(panel, c, "mod",4, 5, BTN_MID,   TEXT_WHITE, "mod");
        addBtn(panel, c, "abs",5, 5, BTN_MID,   TEXT_WHITE, "abs");

        // Row 6: 4 5 6 −
        addBtn(panel, c, "4",  0, 6, BTN_DARK, TEXT_WHITE, "4");
        addBtn(panel, c, "5",  1, 6, BTN_DARK, TEXT_WHITE, "5");
        addBtn(panel, c, "6",  2, 6, BTN_DARK, TEXT_WHITE, "6");
        addBtn(panel, c, "−",  3, 6, BTN_ORANGE, TEXT_WHITE, "-");
        addBtn(panel, c, "x√y",4, 6, BTN_MID, TEXT_WHITE, "xrooty");
        addBtn(panel, c, "EE", 5, 6, BTN_MID, TEXT_WHITE, "ee");

        // Row 7: 1 2 3 +
        addBtn(panel, c, "1",  0, 7, BTN_DARK, TEXT_WHITE, "1");
        addBtn(panel, c, "2",  1, 7, BTN_DARK, TEXT_WHITE, "2");
        addBtn(panel, c, "3",  2, 7, BTN_DARK, TEXT_WHITE, "3");
        addBtn(panel, c, "+",  3, 7, BTN_ORANGE, TEXT_WHITE, "+");
        // Equals spans 2 rows right side
        addBtnSpan(panel, c, "=", 4, 7, 2, 2, BTN_GREEN, TEXT_WHITE, "=");

        // Row 8: 0 (wide) .
        addBtnSpan(panel, c, "0", 0, 8, 2, 1, BTN_DARK, TEXT_WHITE, "0");
        addBtn(panel, c, ".",  2, 8, BTN_DARK, TEXT_WHITE, ".");
        addBtn(panel, c, "ans",3, 8, BTN_MID,  TEXT_BLUE,  "ans");

        return panel;
    }

    // Helper: add single-cell button
    private JButton addBtn(JPanel p, GridBagConstraints c,
                           String label, int col, int row,
                           Color bg, Color fg, String action) {
        c.gridx = col; c.gridy = row; c.gridwidth = 1; c.gridheight = 1;
        JButton btn = makeButton(label, bg, fg, action);
        p.add(btn, c);
        return btn;
    }

    // Helper: add spanning button
    private JButton addBtnSpan(JPanel p, GridBagConstraints c,
                               String label, int col, int row, int cw, int ch,
                               Color bg, Color fg, String action) {
        c.gridx = col; c.gridy = row; c.gridwidth = cw; c.gridheight = ch;
        JButton btn = makeButton(label, bg, fg, action);
        p.add(btn, c);
        c.gridwidth = 1; c.gridheight = 1;
        return btn;
    }

    // ── Button factory ────────────────────────────────────────────────────────
    private JButton makeButton(String label, Color bg, Color fg, String action) {
        JButton btn = new JButton(label) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                // Background gradient
                Color top = bg.brighter();
                Color bot = bg.darker();
                if (getModel().isPressed()) { top = bg.darker(); bot = bg.darker().darker(); }
                GradientPaint gp = new GradientPaint(0, 0, top, 0, getHeight(), bot);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                // Highlight top edge
                g2.setColor(new Color(255,255,255,25));
                g2.fillRoundRect(0, 0, getWidth(), getHeight()/2, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
            @Override protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255,255,255,30));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
                g2.dispose();
            }
        };
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setForeground(fg);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(68, 50));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("action", action);
        btn.putClientProperty("bg", bg);

        // Hover effect
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(bg.brighter()); btn.repaint(); }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(bg);            btn.repaint(); }
        });

        btn.addActionListener(e -> handleAction(action, btn));
        return btn;
    }

    // ═════════════════════════════════════════════════════════════════════════
    // Logic
    // ═════════════════════════════════════════════════════════════════════════
    private double lastAnswer = 0;

    private void handleAction(String action, JButton btn) {
        switch (action) {
            // ── Digits / decimal ───────────────────────────────────────────
            case "0": case "1": case "2": case "3": case "4":
            case "5": case "6": case "7": case "8": case "9":
                appendDigit(action); break;
            case ".":
                if (newInput) { currentInput = "0."; newInput = false; }
                else if (!currentInput.contains(".")) currentInput += ".";
                break;

            // ── Basic operators ────────────────────────────────────────────
            case "+": case "-": case "*": case "/":
                binaryOp(action); break;
            case "=": computeResult(); break;

            // ── Clear / edit ───────────────────────────────────────────────
            case "ac":
                currentInput = "0"; storedValue = 0;
                pendingOp = null; newInput = true; expression = ""; break;
            case "ce":
                currentInput = "0"; newInput = true; break;
            case "del":
                if (!newInput && currentInput.length() > 1)
                    currentInput = currentInput.substring(0, currentInput.length()-1);
                else { currentInput = "0"; newInput = true; } break;
            case "neg":
                if (!currentInput.equals("0"))
                    currentInput = currentInput.startsWith("-")
                            ? currentInput.substring(1) : "-" + currentInput;
                break;
            case "%":
                currentInput = format(Double.parseDouble(currentInput) / 100);
                newInput = true; break;

            // ── Scientific ─────────────────────────────────────────────────
            case "sq":      unary(x -> x * x,         "x²");   break;
            case "cube":    unary(x -> x * x * x,     "x³");   break;
            case "sqrt":    unary(Math::sqrt,          "√");    break;
            case "cbrt":    unary(Math::cbrt,          "∛");    break;
            case "inv_x":   unary(x -> 1.0 / x,       "1/x");  break;
            case "log":     unary(Math::log10,         "log");  break;
            case "ln":      unary(Math::log,           "ln");   break;
            case "exp":     unary(Math::exp,           "eˣ");   break;
            case "10x":     unary(x -> Math.pow(10,x),"10ˣ");  break;
            case "abs":     unary(Math::abs,           "|x|");  break;
            case "fact":    unary(x -> factorial((long)x), "n!"); break;
            case "pow":     binaryOp("pow"); break;
            case "mod":     binaryOp("mod"); break;
            case "xrooty":  binaryOp("xrooty"); break;

            // ── Trig ───────────────────────────────────────────────────────
            case "sin": trigUnary("sin"); break;
            case "cos": trigUnary("cos"); break;
            case "tan": trigUnary("tan"); break;

            // ── Constants ──────────────────────────────────────────────────
            case "pi": currentInput = format(Math.PI); newInput = true; break;
            case "e":  currentInput = format(Math.E);  newInput = true; break;
            case "ee": // scientific notation entry
                if (!currentInput.contains("E"))
                    currentInput += "E"; break;

            // ── Memory ─────────────────────────────────────────────────────
            case "mc": memory = 0; showFlash("M cleared"); break;
            case "mr": currentInput = format(memory); newInput = true; break;
            case "ms": memory = Double.parseDouble(currentInput);
                showFlash("M = " + format(memory)); break;
            case "m+": memory += Double.parseDouble(currentInput);
                showFlash("M = " + format(memory)); break;

            // ── Misc ───────────────────────────────────────────────────────
            case "ans": currentInput = format(lastAnswer); newInput = true; break;
            case "(": expression += "("; break;
            case ")": expression += ")"; break;
            case "mode": toggleMode(btn); break;
            case "inv":  toggleInv(btn);  break;
        }
        updateDisplay();
    }

    // ── Digit append ──────────────────────────────────────────────────────────
    private void appendDigit(String d) {
        if (newInput) { currentInput = d; newInput = false; }
        else if (currentInput.equals("0")) currentInput = d;
        else currentInput += d;
    }

    // ── Unary operation ───────────────────────────────────────────────────────
    @FunctionalInterface interface UnaryOp { double apply(double x); }
    private void unary(UnaryOp op, String sym) {
        double x = Double.parseDouble(currentInput);
        double result = op.apply(x);
        expression = sym + "(" + format(x) + ") =";
        currentInput = format(result);
        lastAnswer = result;
        newInput = true;
    }

    // ── Trig (respects DEG/RAD + INV) ────────────────────────────────────────
    private void trigUnary(String fn) {
        double x = Double.parseDouble(currentInput);
        double rad = isDegrees ? Math.toRadians(x) : x;
        double result;
        String sym;
        if (isInverse) {
            // arc functions — input is ratio, convert result if needed
            switch (fn) {
                case "sin": result = Math.asin(x); sym = "asin"; break;
                case "cos": result = Math.acos(x); sym = "acos"; break;
                default:    result = Math.atan(x); sym = "atan"; break;
            }
            if (isDegrees) result = Math.toDegrees(result);
        } else {
            switch (fn) {
                case "sin": result = Math.sin(rad); sym = "sin"; break;
                case "cos": result = Math.cos(rad); sym = "cos"; break;
                default:    result = Math.tan(rad); sym = "tan"; break;
            }
        }
        expression = sym + "(" + format(x) + ") =";
        currentInput = format(result);
        lastAnswer = result;
        newInput = true;
    }

    // ── Binary operation ──────────────────────────────────────────────────────
    private void binaryOp(String op) {
        double curr = Double.parseDouble(currentInput);
        if (pendingOp != null && !newInput) {
            curr = applyBinary(storedValue, curr, pendingOp);
            expression = format(storedValue) + " " + opSymbol(pendingOp)
                    + " " + format(Double.parseDouble(currentInput));
        } else {
            expression = format(curr) + " " + opSymbol(op);
        }
        storedValue = curr;
        pendingOp = op;
        newInput = true;
    }

    private void computeResult() {
        if (pendingOp == null) return;
        double rhs = Double.parseDouble(currentInput);
        expression = format(storedValue) + " " + opSymbol(pendingOp)
                + " " + format(rhs) + " =";
        double result = applyBinary(storedValue, rhs, pendingOp);
        currentInput = format(result);
        lastAnswer = result;
        storedValue = 0; pendingOp = null; newInput = true;
    }

    private double applyBinary(double a, double b, String op) {
        switch (op) {
            case "+": return a + b;
            case "-": return a - b;
            case "*": return a * b;
            case "/": return b != 0 ? a / b : Double.NaN;
            case "pow": return Math.pow(a, b);
            case "mod": return a % b;
            case "xrooty": return Math.pow(b, 1.0 / a);
        }
        return b;
    }

    private String opSymbol(String op) {
        switch (op) {
            case "+": return "+"; case "-": return "−";
            case "*": return "×"; case "/": return "÷";
            case "pow": return "^"; case "mod": return "mod";
            case "xrooty": return "x√y";
        }
        return op;
    }

    // ── Factorial ─────────────────────────────────────────────────────────────
    private double factorial(long n) {
        if (n < 0) return Double.NaN;
        if (n > 20) return Double.POSITIVE_INFINITY;
        double r = 1;
        for (long i = 2; i <= n; i++) r *= i;
        return r;
    }

    // ── Mode toggles ──────────────────────────────────────────────────────────
    private void toggleMode(JButton btn) {
        isDegrees = !isDegrees;
        btn.setText(isDegrees ? "DEG/RAD" : "RAD/DEG");
        updateDisplay();
    }

    private void toggleInv(JButton btn) {
        isInverse = !isInverse;
        btn.setForeground(isInverse ? TEXT_ORANGE : TEXT_WHITE);
    }

    // ── Display update ────────────────────────────────────────────────────────
    private void updateDisplay() {
        // Trim crazy-long numbers
        String text = currentInput;
        if (text.equals("NaN")) text = "Error";
        if (text.equals("Infinity") || text.equals("-Infinity")) text = "Overflow";
        displayField.setText(text);

        expressionLabel.setText(expression.isEmpty() ? " " : expression);

        // Update mode label
        Container parent = displayField.getParent();
        if (parent != null) {
            for (Component comp : parent.getComponents()) {
                if (comp instanceof JPanel) {
                    for (Component inner : ((JPanel)comp).getComponents()) {
                        if ("modeLabel".equals(inner.getName())) {
                            ((JLabel)inner).setText(isDegrees ? "DEG" : "RAD");
                        }
                    }
                }
            }
        }
    }

    // ── Flash message ─────────────────────────────────────────────────────────
    private void showFlash(String msg) {
        String prev = expressionLabel.getText();
        expressionLabel.setText(msg);
        Timer t = new Timer(1500, e -> expressionLabel.setText(prev));
        t.setRepeats(false); t.start();
    }

    // ── Format number ─────────────────────────────────────────────────────────
    private String format(double d) {
        if (Double.isNaN(d))      return "NaN";
        if (Double.isInfinite(d)) return "Infinity";
        String s = FMT.format(d);
        return s;
    }

    // ═════════════════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        // Enable anti-aliasing system-wide
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        // Use system look and feel, then override
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}

        SwingUtilities.invokeLater(ScientificCalculator::new);
    }
}