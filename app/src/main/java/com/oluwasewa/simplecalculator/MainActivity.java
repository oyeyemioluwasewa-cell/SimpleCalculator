package com.oluwasewa.simplecalculator;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    // Standard Math Display Elements
    private GridLayout scientificGrid, calculatorGrid;
    private TextView expressionDisplay, resultDisplay;
    private Button btnScientific;
    private boolean scientificVisible = false;
    private String expression = "";
    private double firstNumber = 0;
    private String pendingOperation = "";

    // Menu and Overlay Layout Frameworks
    private Spinner modeSpinner;
    private LinearLayout matrixLayout, statsLayout, converterLayout;

    // Direct Input Handling Fields
    private EditText m00, m01, m10, m11;
    private EditText etStatsInput, etConvertInput;
    private EditText activeEditText = null; // Tracks active focus across features

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // UI Core Connections
        expressionDisplay = findViewById(R.id.expressionDisplay);
        resultDisplay = findViewById(R.id.resultDisplay);
        scientificGrid = findViewById(R.id.scientificGrid);
        calculatorGrid = findViewById(R.id.calculatorGrid);
        btnScientific = findViewById(R.id.btnScientific);

        // Module Layout Hooks
        matrixLayout = findViewById(R.id.matrixLayout);
        statsLayout = findViewById(R.id.statsLayout);
        converterLayout = findViewById(R.id.converterLayout);

        // Advanced Panel Forms Hooking
        m00 = findViewById(R.id.m00); m01 = findViewById(R.id.m01);
        m10 = findViewById(R.id.m10); m11 = findViewById(R.id.m11);
        etStatsInput = findViewById(R.id.etStatsInput);
        etConvertInput = findViewById(R.id.etConvertInput);

        // Focus Handlers
        setupInputFocusListeners();

        setupModeSpinner();
        setupNumericButtons();
        setupBasicOperatorButtons();
        setupScientificButtons();
        setupControlButtons();
        setupBonusModuleListeners();
    }

    private void setupInputFocusListeners() {
        m00.setOnFocusChangeListener((v, hasFocus) -> { if(hasFocus) activeEditText = m00; });
        m01.setOnFocusChangeListener((v, hasFocus) -> { if(hasFocus) activeEditText = m01; });
        m10.setOnFocusChangeListener((v, hasFocus) -> { if(hasFocus) activeEditText = m10; });
        m11.setOnFocusChangeListener((v, hasFocus) -> { if(hasFocus) activeEditText = m11; });
        etStatsInput.setOnFocusChangeListener((v, hasFocus) -> { if(hasFocus) activeEditText = etStatsInput; });
        etConvertInput.setOnFocusChangeListener((v, hasFocus) -> { if(hasFocus) activeEditText = etConvertInput; });
    }

    private void setupModeSpinner() {
        modeSpinner = findViewById(R.id.modeSpinner);
        String[] modes = {"General Math", "Matrix Mode (2x2)", "Statistics Panel", "Unit Converter"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, modes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        modeSpinner.setAdapter(adapter);

        modeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // Clear state states gracefully
                matrixLayout.setVisibility(View.GONE);
                statsLayout.setVisibility(View.GONE);
                converterLayout.setVisibility(View.GONE);
                calculatorGrid.setVisibility(View.VISIBLE);
                btnScientific.setVisibility(View.VISIBLE);
                activeEditText = null;
                expressionDisplay.setText("");
                resultDisplay.setText("0");

                if (position == 1) { // Matrix
                    matrixLayout.setVisibility(View.VISIBLE);
                    calculatorGrid.setVisibility(View.GONE);
                    btnScientific.setVisibility(View.GONE);
                    scientificGrid.setVisibility(View.GONE);
                } else if (position == 2) { // Statistics
                    statsLayout.setVisibility(View.VISIBLE);
                    etStatsInput.requestFocus();
                } else if (position == 3) { // Converter
                    converterLayout.setVisibility(View.VISIBLE);
                    etConvertInput.requestFocus();
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void append(String value) {
        if (activeEditText != null && (matrixLayout.getVisibility() == View.VISIBLE || statsLayout.getVisibility() == View.VISIBLE || converterLayout.getVisibility() == View.VISIBLE)) {
            int start = activeEditText.getSelectionStart();
            int end = activeEditText.getSelectionEnd();
            activeEditText.getText().replace(Math.min(start, end), Math.max(start, end), value);
        } else {
            expression += value;
            expressionDisplay.setText(expression);
        }
    }

    private void setupBonusModuleListeners() {
        // 1. Matrix Determinant & Inverse Operations
        findViewById(R.id.btnCalcMatrix).setOnClickListener(v -> {
            try {
                double a = Double.parseDouble(m00.getText().toString());
                double b = Double.parseDouble(m01.getText().toString());
                double c = Double.parseDouble(m10.getText().toString());
                double d = Double.parseDouble(m11.getText().toString());

                double det = (a * d) - (b * c);
                expressionDisplay.setText("Det = " + det);

                if (det != 0) {
                    double inv00 = d / det;
                    double inv01 = -b / det;
                    double inv10 = -c / det;
                    double inv11 = a / det;
                    resultDisplay.setText(String.format("Inv: [%.2f, %.2f / %.2f, %.2f]", inv00, inv01, inv10, inv11));
                } else {
                    resultDisplay.setText("Inverse: Doesn't Exist (Det=0)");
                }
            } catch (Exception e) {
                resultDisplay.setText("Input Error");
            }
        });

        // 2. Statistical Mean & Standard Deviation
        findViewById(R.id.btnCalcStats).setOnClickListener(v -> {
            try {
                String input = etStatsInput.getText().toString();
                String[] tokens = input.split(",");
                ArrayList<Double> nums = new ArrayList<>();
                double sum = 0;

                for (String t : tokens) {
                    if(!t.trim().isEmpty()) {
                        nums.add(Double.parseDouble(t.trim()));
                        sum += Double.parseDouble(t.trim());
                    }
                }

                double mean = sum / nums.size();
                double sqSum = 0;
                for (double num : nums) {
                    sqSum += Math.pow(num - mean, 2);
                }
                double stdDev = Math.sqrt(sqSum / nums.size());

                expressionDisplay.setText("Mean = " + mean);
                resultDisplay.setText("Std Dev = " + String.format("%.4f", stdDev));
            } catch (Exception e) {
                resultDisplay.setText("Format Error");
            }
        });

        // 3. Unit Conversion (Meters to Feet)
        findViewById(R.id.btnCalcConvert).setOnClickListener(v -> {
            try {
                double meters = Double.parseDouble(etConvertInput.getText().toString());
                double feet = meters * 3.28084;
                expressionDisplay.setText(meters + " Meters");
                resultDisplay.setText(String.format("%.3f Feet", feet));
            } catch (Exception e) {
                resultDisplay.setText("Error");
            }
        });
    }

    private void setupNumericButtons() {
        int[] numericIds = {R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4, R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9};
        for (int id : numericIds) {
            Button btn = findViewById(id);
            btn.setOnClickListener(v -> append(btn.getText().toString()));
        }
        findViewById(R.id.btnDecimal).setOnClickListener(v -> append("."));
        findViewById(R.id.btnComma).setOnClickListener(v -> append(",")); // Integrated comma handler
    }

    private void setupBasicOperatorButtons() {
        findViewById(R.id.btnPlus).setOnClickListener(v -> append("+"));
        findViewById(R.id.btnMinus).setOnClickListener(v -> append("-"));
        findViewById(R.id.btnMultiply).setOnClickListener(v -> append("×"));
        findViewById(R.id.btnDivide).setOnClickListener(v -> append("÷"));
    }

    private void setupScientificButtons() {
        findViewById(R.id.sinButton).setOnClickListener(v -> append("sin("));
        findViewById(R.id.cosButton).setOnClickListener(v -> append("cos("));
        findViewById(R.id.tanButton).setOnClickListener(v -> append("tan("));
        findViewById(R.id.sinhButton).setOnClickListener(v -> append("sinh("));
        findViewById(R.id.coshButton).setOnClickListener(v -> append("cosh("));
        findViewById(R.id.tanhButton).setOnClickListener(v -> append("tanh("));
        findViewById(R.id.logButton).setOnClickListener(v -> append("log("));
        findViewById(R.id.lnButton).setOnClickListener(v -> append("ln("));
        findViewById(R.id.sqrtButton).setOnClickListener(v -> append("sqrt("));
        findViewById(R.id.btnOpenBracket).setOnClickListener(v -> append("("));
        findViewById(R.id.btnCloseBracket).setOnClickListener(v -> append(")"));
        findViewById(R.id.piButton).setOnClickListener(v -> append(String.valueOf(Math.PI)));
        findViewById(R.id.eButton).setOnClickListener(v -> append(String.valueOf(Math.E)));

        findViewById(R.id.squareButton).setOnClickListener(v -> {
            try {
                double value = Double.parseDouble(expression);
                double result = value * value;
                resultDisplay.setText(String.valueOf(result));
                expression = String.valueOf(result);
            } catch (Exception e) {
                resultDisplay.setText("Error");
            }
        });

        findViewById(R.id.nprButton).setOnClickListener(v -> handlePermutationCombination("nPr"));
        findViewById(R.id.ncrButton).setOnClickListener(v -> handlePermutationCombination("nCr"));
    }

    private void handlePermutationCombination(String op) {
        try {
            firstNumber = Double.parseDouble(expression);
            pendingOperation = op;
            expression = "";
            expressionDisplay.setText(firstNumber + " " + op);
        } catch (Exception e) {
            resultDisplay.setText("Error");
        }
    }

    private void setupControlButtons() {
        btnScientific.setOnClickListener(v -> {
            scientificVisible = !scientificVisible;
            scientificGrid.setVisibility(scientificVisible ? View.VISIBLE : View.GONE);
            btnScientific.setText(scientificVisible ? "Basic Mode" : "Scientific Mode");
        });

        findViewById(R.id.btnClear).setOnClickListener(v -> {
            // Wipes display views and calculations out alongside the active container input box
            if (activeEditText != null) {
                activeEditText.setText("");
            }
            expression = "";
            pendingOperation = "";
            firstNumber = 0;
            expressionDisplay.setText("");
            resultDisplay.setText("0");
        });

        findViewById(R.id.btnBackspace).setOnClickListener(v -> {
            if (activeEditText != null) {
                String currentText = activeEditText.getText().toString();
                if (currentText.length() > 0) {
                    activeEditText.setText(currentText.substring(0, currentText.length() - 1));
                }
            } else {
                if (expression.length() > 0) {
                    expression = expression.substring(0, expression.length() - 1);
                    expressionDisplay.setText(expression);
                }
            }
        });

        findViewById(R.id.btnEquals).setOnClickListener(v -> handleEvaluation());
    }

    private void handleEvaluation() {
        if (pendingOperation.equals("nPr") || pendingOperation.equals("nCr")) {
            try {
                int n = (int) firstNumber;
                int r = Integer.parseInt(expression);
                double result = pendingOperation.equals("nPr") ?
                        (factorial(n) / factorial(n - r)) :
                        (factorial(n) / (factorial(r) * factorial(n - r)));

                resultDisplay.setText(String.valueOf(result));
                expression = String.valueOf(result);
                pendingOperation = "";
            } catch (Exception e) {
                resultDisplay.setText("Error");
            }
            return;
        }

        double result = evaluateExpression(expression);
        if (Double.isNaN(result)) {
            resultDisplay.setText("Error");
        } else {
            if (result % 1 == 0) {
                resultDisplay.setText(String.valueOf((long) result));
            } else {
                resultDisplay.setText(String.valueOf(result));
            }
        }
    }

    private double evaluateExpression(String expr) {
        try {
            expr = expr.replace("×", "*");
            expr = expr.replace("÷", "/");
            expr = handleFunctions(expr);
            return evaluateSimple(expr);
        } catch (Exception e) {
            return Double.NaN;
        }
    }

    private String handleFunctions(String expr) {
        while (expr.contains("sin(")) expr = replaceFunc(expr, "sin", true);
        while (expr.contains("cos(")) expr = replaceFunc(expr, "cos", true);
        while (expr.contains("tan(")) expr = replaceFunc(expr, "tan", true);
        while (expr.contains("sinh(")) expr = replaceFunc(expr, "sinh", false);
        while (expr.contains("cosh(")) expr = replaceFunc(expr, "cosh", false);
        while (expr.contains("tanh(")) expr = replaceFunc(expr, "tanh", false);
        while (expr.contains("log(")) expr = replaceSpecial(expr, "log");
        while (expr.contains("ln(")) expr = replaceSpecial(expr, "ln");
        while (expr.contains("sqrt(")) expr = replaceSpecial(expr, "sqrt");
        return expr;
    }

    private String replaceFunc(String expr, String func, boolean trig) {
        int start = expr.indexOf(func + "(");
        int open = start + func.length() + 1;
        int close = findClosing(expr, open - 1);
        if (close == expr.length()) {
            expr = expr + ")";
            close = expr.length() - 1;
        }
        String inside = expr.substring(open, close);
        double value = evaluateSimple(inside);
        double result;

        if (trig) {
            double radians = Math.toRadians(value);
            if (func.equals("sin")) result = Math.sin(radians);
            else if (func.equals("cos")) result = Math.cos(radians);
            else result = Math.tan(radians);
        } else {
            if (func.equals("sinh")) result = Math.sinh(value);
            else if (func.equals("cosh")) result = Math.cosh(value);
            else result = Math.tanh(value);
        }
        return expr.substring(0, start) + result + expr.substring(close + 1);
    }

    private String replaceSpecial(String expr, String func) {
        int start = expr.indexOf(func + "(");
        int open = start + func.length() + 1;
        int close = findClosing(expr, open - 1);
        if (close == expr.length()) {
            expr = expr + ")";
            close = expr.length() - 1;
        }
        String inside = expr.substring(open, close);
        double value = evaluateSimple(inside);
        double result;

        if (func.equals("log")) result = Math.log10(value);
        else if (func.equals("ln")) result = Math.log(value);
        else result = Math.sqrt(value);

        return expr.substring(0, start) + result + expr.substring(close + 1);
    }

    private int findClosing(String expr, int openPos) {
        int count = 0;
        for (int i = openPos; i < expr.length(); i++) {
            if (expr.charAt(i) == '(') count++;
            if (expr.charAt(i) == ')') count--;
            if (count == 0) return i;
        }
        return expr.length();
    }

    private double evaluateSimple(String expr) {
        expr = solveMultiplyDivide(expr);
        return solveAddSubtract(expr);
    }

    private String solveMultiplyDivide(String expr) {
        while (expr.contains("*") || expr.contains("/")) {
            int mul = expr.indexOf("*");
            int div = expr.indexOf("/");
            int index = (mul == -1) ? div : ((div == -1) ? mul : Math.min(mul, div));

            int left = index - 1;
            int right = index + 1;

            while (left > 0 && (Character.isDigit(expr.charAt(left - 1)) || expr.charAt(left - 1) == '.' || expr.charAt(left - 1) == '-')) left--;
            while (right < expr.length() - 1 && (Character.isDigit(expr.charAt(right + 1)) || expr.charAt(right + 1) == '.')) right++;

            double a = Double.parseDouble(expr.substring(left, index));
            double b = Double.parseDouble(expr.substring(index + 1, right + 1));
            double result = (expr.charAt(index) == '*') ? (a * b) : (a / b);

            expr = expr.substring(0, left) + result + expr.substring(right + 1);
        }
        return expr;
    }

    private double solveAddSubtract(String expr) {
        String[] parts = expr.split("(?=[+-])");
        double result = 0;
        for (String part : parts) {
            if (part.isEmpty() || part.equals("+")) continue;
            if (part.startsWith("+")) result += Double.parseDouble(part.substring(1));
            else if (part.startsWith("-")) {
                if(part.length() == 1) continue;
                result += Double.parseDouble(part);
            }
            else result += Double.parseDouble(part);
        }
        return result;
    }

    private long factorial(int n) {
        long result = 1;
        for (int i = 1; i <= n; i++) result *= i;
        return result;
    }
}