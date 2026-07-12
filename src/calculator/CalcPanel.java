package calculator;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * 
 * @author EDEN COMPUTERS
 */
public class CalcPanel extends JPanel implements ActionListener {
    
    JTextField ansArea;
    String[] data = { "shift", "MC", "M+-", "MR", "MS",
                      "sin", "cos", "tan", "sinh", "cosh",
                      "tanh", "Pi", "e", "C" , "Del",
                      "x^2", "1/x", "|x|", "exp", "mod",
                      "sqrtx", "(", ")", "n!", "\\",
                      "xPy", "7", "8", "9", "*",
                      "10Px", "4", "5", "6", "-",
                      "log", "1", "2", "3", "+",
                      "ln", "+/-", "0", ".", "="
                    };
    JButton[] btnArray;
    
    private boolean shifttPressed = false;
    private double memoryValue = 0.0;
    
    private final static int BTN_WIDTH = 76;
    private final static int BTN_HEIGHT = 45;
    
    Color BACKGROUND = new Color(32, 32, 32);
    Color NUMBER_BTN = new Color(58, 58, 58);
    Color FUNCTION_BTN = new Color(74, 74, 74);
    Color EQUALS_BTN = new Color(242, 150, 32);
    Color DISPLAY = new Color(25, 25, 25);
    
    public CalcPanel() {
        this.setLayout(null);
        
        ansArea = new JTextField();
        btnArray = new JButton[data.length];
        
        this.setBackground(BACKGROUND);
        
        initComponents();
        
        this.add(ansArea);
        for(int i = 0; i < data.length; i++) {
            this.add(btnArray[i]);
        }
    }
    
    private void initComponents() {
        Font fnbtn = new Font("Monospaced", Font.BOLD, 12);
        Font fnnum = new Font("Monospaced", Font.BOLD, 18);
        Font fntxt = new Font("Monospaced", Font.BOLD, 24);
        
        ansArea.setBounds(10, 15, 394, 110);
        ansArea.setFont(fntxt);
        ansArea.setText("0");
        ansArea.setHorizontalAlignment(SwingConstants.RIGHT);
        ansArea.setBackground(DISPLAY);
        ansArea.setForeground(Color.WHITE);
        ansArea.setCaretColor(Color.WHITE);
        ansArea.setEditable(false);
        
        int x = 10;
        int y = 145;
        for(int i = 0 ; i < data.length ; i++) {
            btnArray[i] = new JButton();
            btnArray[i].setText(data[i]);
            btnArray[i].setBounds(x, y, BTN_WIDTH, BTN_HEIGHT);
            btnArray[i].setFont(fnbtn);
            btnArray[i].setForeground(Color.WHITE);
            btnArray[i].addActionListener(this);
            btnArray[i].setFocusable(false);
            
            try {
                if(Integer.parseInt(data[i]) > -1) {
                    btnArray[i].setBackground(NUMBER_BTN);
                    btnArray[i].setFont(fnnum);
                }
            } catch(NumberFormatException e) {
                btnArray[i].setBackground(FUNCTION_BTN);
            }
            
            if(data[i].equals("=")) {
                btnArray[i].setBackground(EQUALS_BTN);
            }
            
            x += BTN_WIDTH + 4;
            if((i + 1) % 5 == 0 && i + 1 != data.length) {
               x = 10;
               y += BTN_HEIGHT + 4;
            }
        }
    }
    
    public boolean getShift() {
        return shifttPressed;
    }
    
    public void toggleShift() {
        shifttPressed = !shifttPressed; 
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String btnPressed = e.getActionCommand();
        String currentText = ansArea.getText();
        
        if (currentText.equals("0") || currentText.equals("Error") || currentText.equals("NaN")){
            currentText = "";
        }
        
        try {
            Integer.parseInt(btnPressed);
            ansArea.setText(currentText + btnPressed);
            return;
        } catch(NumberFormatException ex) {
            if (btnPressed.equals(".")) {
                String seg = getCurrentNumberSegment(currentText);
                if (seg.contains(".")) {
                    return;
                }
                if (currentText.isEmpty() || seg.isEmpty()) {
                    ansArea.setText( "0." + currentText);
                } else {
                    ansArea.setText(currentText + ".");
                }
                return;
            }
        }
        
        switch(btnPressed) {
            case "shift":
                toggleShift();
                handleShiftPressed();
                break;
            case "=":
                handleEqualsToPressed();
                break;
            case "C":
                ansArea.setText("0");
                break;
            case "Del":
                if (!currentText.isEmpty()) {
                    ansArea.setText(currentText.substring(0, currentText.length() - 1));
                }
                if (ansArea.getText().isEmpty()) {
                    ansArea.setText("0");
                }
                break;
            case "+/-": {
                String seg = getCurrentNumberSegment(currentText);
                if (seg.isEmpty()) {
                    break;
                }
                String before = currentText.substring(0, currentText.length() - seg.length());
                if (before.endsWith("-")) {
                    ansArea.setText(before.substring(0, before.length() - 1) + seg);
                } else {
                    ansArea.setText(before + "-" + seg);
                }
                break;
            }
            case "Pi":
                ansArea.setText(currentText + "Pi");
                break;
            case "e":
                ansArea.setText(currentText + "e");
                break;
            
            case "MS":
                try {
                    memoryValue = Double.parseDouble(evaluateExpression(ansArea.getText()));
                } catch(Exception ex) { memoryValue = 0.0; }
                break;
            case "MC":
                memoryValue = 0.0;
                break;
            case "M+-":
                try {
                    memoryValue += Double.parseDouble(evaluateExpression(ansArea.getText()));
                } catch(Exception ex) {}
                break;
            case "MR":
                try {
                    ansArea.setText(ansArea.getText() + memoryValue);
                } catch(Exception ex) {}
                break;

            case "+": case "-": case "*": case "\\": case "mod": case "xPy": {
                String trimmed = currentText.trim();

                if (trimmed.isEmpty()) {
                    if (btnPressed.equals("-")) {
                        ansArea.setText("-");
                    }
                    break;
                }

                String lastOp = getLastOperatorToken(trimmed);
                if (lastOp != null) {
                    if (btnPressed.equals("-") && !lastOp.equals("-")) {
                        ansArea.setText(trimmed + " -");
                    } else {
                        String withoutLastOp = removeLastToken(trimmed);
                        String prefix = withoutLastOp.isEmpty() ? "" : withoutLastOp + " ";
                        ansArea.setText(prefix + btnPressed + " ");
                    }
                } else {
                    ansArea.setText(trimmed + " " + btnPressed + " ");
                }
                break;
            }
            
            case "sin": case "cos": case "tan": case "sinh": case "cosh": case "tanh":
            case "sin-1": case "cos-1": case "tan-1": case "sinh-1": case "cosh-1": case "tanh-1":
            case "log": case "ln": case "exp": case "10Px":
                ansArea.setText(currentText + btnPressed + "(");
                break;
            case "sqrtx":
                ansArea.setText(currentText + "sqrt(");
                break;
            case "x^2":
                ansArea.setText(currentText + "^2");
                break;
            case "1/x":
                ansArea.setText(currentText + "1\\(");
                break;
            case "|x|":
                ansArea.setText(currentText + "abs(");
                break;
            case "n!":
                ansArea.setText(currentText + "!");
                break;
            case "(": case ")":
                ansArea.setText(currentText + btnPressed);
                break;
        }
    }
    
    private void handleShiftPressed() {
        String[] normalFuncs = {"sin", "cos", "tan", "sinh", "cosh", "tanh"};
        String[] shiftFuncs  = {"sin-1", "cos-1", "tan-1", "sinh-1", "cosh-1", "tanh-1"};
        
        for(int i = 0; i < 6; i++) {
            btnArray[5 + i].setText(shifttPressed ? shiftFuncs[i] : normalFuncs[i]);
        }
    }
    
    private void handleEqualsToPressed() {
        String input = ansArea.getText();
        if(input.isEmpty() || input.equals("0")) return;
        
        String result = evaluateExpression(input);
        ansArea.setText(result);
    }

    //---------------------- Helpers -------------------------
    
    private String getCurrentNumberSegment(String text) {
        int i = text.length() - 1;
        String segment = "";
        while (i >= 0 && (Character.isDigit(text.charAt(i)) || text.charAt(i) == '.')) {
            segment = text.charAt(i) + segment;
            i--;
        }
        return segment;
    }
    
    private String getLastOperatorToken(String trimmed) {
        if (trimmed.isEmpty()) return null;
        String[] parts = trimmed.split("\\s+");
        String last = parts[parts.length - 1];
        return isOperator(last) ? last : null;
    }

    private String removeLastToken(String trimmed) {
        String[] parts = trimmed.split("\\s+");
        if (parts.length <= 1) return "";
        String token = "";
        for (int i = 0; i < parts.length - 1; i++) {
            if (i > 0) token += " ";
             token += parts[i];
        }
        return token;
    }
    
    //------------------------- Evaluation -------------------------
    public String evaluateExpression(String exp) {
        try {
            ArrayList<String> tokens = parseTokens(exp);
            double result = evalInfix(tokens);
            
            if (result == (long) result) {
                return String.format("%d", (long) result);
            } else {
                return String.valueOf(result);
            }
        } catch (Exception e) {
            return "Error";
        }
    }
    
    private ArrayList<String> parseTokens(String exp) {
        ArrayList<String> tokens = new ArrayList<>();
        int i = 0;
        while(i < exp.length()) {
            char c = exp.charAt(i);
            
            // if the character is whitespace skip it
            if(Character.isWhitespace(c)) {
                i++;
                continue;
            }
            
            // if the character is a digit or dp
            if(Character.isDigit(c) || c == '.') {
                String token = "";
                while(i < exp.length() && (Character.isDigit(exp.charAt(i)) || exp.charAt(i) == '.')) {
                    token += exp.charAt(i++);
                }
                
                // also add Px 
                if (i + 1 < exp.length() && exp.charAt(i) == 'P' && exp.charAt(i + 1) == 'x') {
                    token += "Px";
                    i += 2;
                }
                tokens.add(token);
                //read function names
            } else if(Character.isLetter(c) || c == '-' && (i + 1 < exp.length() && Character.isLetter(exp.charAt(i+1)))){
                String token = "";
                while(i < exp.length() && (Character.isLetter(exp.charAt(i)) || exp.charAt(i) == '-' || Character.isDigit(exp.charAt(i)))) {
                    token += exp.charAt(i++);
                }
                tokens.add(token);
            } else {
                tokens.add(String.valueOf(c));
                i++;
            }
        }
        return tokens;
    }
    
    /**
     * uses the shunting yard algorithm
     * 
     * @param tokens array list after the string was tokenized
     * @return 
     */
    private double evalInfix(ArrayList<String> tokens) {
        Stack<Double> values = new Stack<>();
        Stack<String> ops = new Stack<>();
        
        for (int i = 0; i < tokens.size(); i++) {
            String token = tokens.get(i);
            
            if (isNumber(token)) {
                values.push(Double.parseDouble(token));
            } else if (token.equals("Pi")) {
                values.push(Math.PI);
            } else if (token.equals("e")) {
                values.push(Math.E);
            } else if (isFunction(token)) {
                ops.push(token);
            } else if (token.equals("(")) {
                ops.push(token);
            } else if (token.equals(")")) {
                while (!ops.isEmpty() && !ops.peek().equals("(")) {
                    values.push(applyOp(ops.pop(), values));
                }
                if (!ops.isEmpty()) ops.pop(); // pops the left paranthesis
                
                if (!ops.isEmpty() && isFunction(ops.peek())) {
                    values.push(applyFunction(ops.pop(), values.pop()));
                }
            } else if (token.equals("!")) {
                if(!values.isEmpty()) {
                    values.push(factorial(values.pop()));
                }
            } else if (isOperator(token)) {
                
                if (token.equals("-") && (i == 0 || tokens.get(i-1).equals("(") || isOperator(tokens.get(i-1)))) {
                    values.push(0.0);
                }
                while (!ops.isEmpty() && hasPrecedence(token, ops.peek())) {
                    values.push(applyOp(ops.pop(), values));
                }
                ops.push(token);
            }
        }
        
        while (!ops.isEmpty()) {
            String op = ops.pop();
            if (op.equals("(") || op.equals(")")) {
                ansArea.setText("Error");
            }
            values.push(applyOp(op, values));
        }
        
        return values.isEmpty() ? 0 : values.pop();
    }
    
    private boolean isNumber(String token) {
        try {
            Double.parseDouble(token);
            return true;
        } catch(NumberFormatException e) { return false; }
    }
    
    private boolean isOperator(String token) {
        return token.equals("+") || token.equals("-") || token.equals("*") || 
               token.equals("\\") || token.equals("^") || token.equals("mod") || token.equals("xPy");
    }
    
    private boolean isFunction(String token) {
        return token.equals("sin") || token.equals("cos") || token.equals("tan") ||
               token.equals("sinh") || token.equals("cosh") || token.equals("tanh") ||
               token.equals("sin-1") || token.equals("cos-1") || token.equals("tan-1") ||
               token.equals("sinh-1") || token.equals("cosh-1") || token.equals("tanh-1") ||
               token.equals("log") || token.equals("ln") || token.equals("abs") || 
               token.equals("sqrt") || token.equals("exp") || token.equals("10Px");
    }
    
    private boolean hasPrecedence(String op1, String op2) {
        if (op2.equals("(") || op2.equals(")")) return false;
        int p1 = getPriority(op1);
        int p2 = getPriority(op2);

        if (p1 == 3 && p2 == 3) {
            return false;
        }
        return p2 >= p1;
    }
    
    private int getPriority(String op) {
        if (op.equals("+") || op.equals("-")) return 1;
        if (op.equals("*") || op.equals("\\") || op.equals("mod")) return 2;
        if (op.equals("^") || op.equals("xPy")) return 3;
        return 0;
    }
    
    private double applyOp(String op, Stack<Double> values) {
        if(values.size() < 2) {
            throw new RuntimeException("Malformed expression");
        }
        double b = values.pop();
        double a = values.pop();
        switch (op) {
            case "+": return a + b;
            case "-": return a - b;
            case "*": return a * b;
            case "\\":
                if (b == 0) {
                    throw new ArithmeticException("Division by zero");
                }
                return a / b;
            case "mod": return a % b;
            case "^": return Math.pow(a, b);
            case "xPy": return Math.pow(a, b);
        }
        return 0.0;
    }
    
    private double applyFunction(String func, double val) {
        switch(func) {
            case "sin": return Math.sin(Math.toRadians(val));
            case "cos": return Math.cos(Math.toRadians(val));
            case "tan": return Math.tan(Math.toRadians(val));
            case "sin-1": return Math.toDegrees(Math.asin(val));
            case "cos-1": return Math.toDegrees(Math.acos(val));
            case "tan-1": return Math.toDegrees(Math.atan(val));
            case "sinh": return Math.sinh(val);
            case "cosh": return Math.cosh(val);
            case "tanh": return Math.tanh(val);
            case "sinh-1": return Math.log(val + Math.sqrt(val*val + 1));
            case "cosh-1": return Math.log(val + Math.sqrt(val*val - 1));
            case "tanh-1": return 0.5 * Math.log((1 + val) / (1 - val));
            case "log": return Math.log10(val);
            case "ln": return Math.log(val);
            case "abs": return Math.abs(val);
            case "sqrt": return Math.sqrt(val);
            case "exp": return Math.exp(val);
            case "10Px": return Math.pow(10, val);
        }
        return 0.0;
    }
    
    private double factorial(double n) {
        if (n < 0) {
            throw new RuntimeException("Factorial of negative number");
        }
        double fact = 1;
        for (int i = 1; i <= (int)n; i++) fact *= i;
        return fact;
    }
    
}