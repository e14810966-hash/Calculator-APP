package com.example.calculator;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

/**
 * MainActivity
 * ------------
 * Handles all UI interactions. Math logic is delegated to CalculatorEngine.
 *
 * MODES:
 *   Basic      → standard arithmetic (+ - × ÷)
 *   Scientific → trig, hyperbolic, log, power, combinatorics
 *   Matrix     → 2×2 add, subtract, multiply, determinant, transpose
 *   Stats      → mean, median, mode, std dev, variance, sum, min, max, range
 */
public class MainActivity extends AppCompatActivity {

    // ── Engine ──
    private final CalculatorEngine engine = new CalculatorEngine();

    // ── Display ──
    private TextView tvExpression, tvResult;

    // ── Panels ──
    private LinearLayout panelBasic, panelStats;
    private ScrollView  panelScientific, panelMatrix;

    // ── Calculator state ──
    private StringBuilder currentInput = new StringBuilder();
    private double   firstOperand  = 0;
    private double   secondOperand = 0;
    private String   operator      = "";
    private boolean  resultShown   = false;   // true after "=" is pressed
    private boolean  awaitingSecondOperand = false;

    // ─────────────────────────────────────────────────────────────────────────
    // LIFECYCLE
    // ─────────────────────────────────────────────────────────────────────────

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Wire up display
        tvExpression = findViewById(R.id.tvExpression);
        tvResult     = findViewById(R.id.tvResult);

        // Wire up panels
        panelBasic      = findViewById(R.id.panelBasic);
        panelScientific = findViewById(R.id.panelScientific);
        panelMatrix     = findViewById(R.id.panelMatrix);
        panelStats      = findViewById(R.id.panelStats);

        setupModeButtons();
        setupBasicButtons();
        setupScientificButtons();
        setupMatrixButtons();
        setupStatButtons();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // MODE SWITCHING
    // ─────────────────────────────────────────────────────────────────────────

    private void setupModeButtons() {
        findViewById(R.id.btnBasicMode).setOnClickListener(v -> showPanel("basic"));
        findViewById(R.id.btnSciMode).setOnClickListener(v  -> showPanel("sci"));
        findViewById(R.id.btnMatrixMode).setOnClickListener(v -> showPanel("matrix"));
        findViewById(R.id.btnStatMode).setOnClickListener(v -> showPanel("stats"));
    }

    private void showPanel(String mode) {
        panelBasic.setVisibility(View.GONE);
        panelScientific.setVisibility(View.GONE);
        panelMatrix.setVisibility(View.GONE);
        panelStats.setVisibility(View.GONE);

        switch (mode) {
            case "basic":  panelBasic.setVisibility(View.VISIBLE);      break;
            case "sci":    panelScientific.setVisibility(View.VISIBLE);  break;
            case "matrix": panelMatrix.setVisibility(View.VISIBLE);      break;
            case "stats":  panelStats.setVisibility(View.VISIBLE);       break;
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // BASIC CALCULATOR
    // ─────────────────────────────────────────────────────────────────────────

    private void setupBasicButtons() {
        // Digit buttons
        int[] digitIds   = {R.id.btn0,R.id.btn1,R.id.btn2,R.id.btn3,R.id.btn4,
                R.id.btn5,R.id.btn6,R.id.btn7,R.id.btn8,R.id.btn9};
        String[] digits  = {"0","1","2","3","4","5","6","7","8","9"};

        for (int i = 0; i < digitIds.length; i++) {
            final String digit = digits[i];
            findViewById(digitIds[i]).setOnClickListener(v -> appendDigit(digit));
        }

        // Decimal
        findViewById(R.id.btnDecimal).setOnClickListener(v -> appendDecimal());

        // Operators
        findViewById(R.id.btnAdd).setOnClickListener(v      -> setOperator("+"));
        findViewById(R.id.btnSubtract).setOnClickListener(v -> setOperator("-"));
        findViewById(R.id.btnMultiply).setOnClickListener(v -> setOperator("×"));
        findViewById(R.id.btnDivide).setOnClickListener(v   -> setOperator("÷"));

        // Actions
        findViewById(R.id.btnEquals).setOnClickListener(v     -> calculateResult());
        findViewById(R.id.btnClear).setOnClickListener(v      -> clearAll());
        findViewById(R.id.btnToggleSign).setOnClickListener(v -> toggleSign());
        findViewById(R.id.btnPercent).setOnClickListener(v    -> applyPercent());
    }

    // ── Input helpers ──

    private void appendDigit(String digit) {
        if (resultShown) {
            // Start fresh after a result, unless chaining with an operator
            currentInput.setLength(0);
            resultShown = false;
        }
        if (awaitingSecondOperand) {
            currentInput.setLength(0);
            awaitingSecondOperand = false;
        }
        // Prevent multiple leading zeros
        if (currentInput.toString().equals("0") && !digit.equals(".")) {
            currentInput.setLength(0);
        }
        currentInput.append(digit);
        tvResult.setText(currentInput.toString());
    }

    private void appendDecimal() {
        if (resultShown || awaitingSecondOperand) {
            currentInput.setLength(0);
            currentInput.append("0");
            resultShown = false;
            awaitingSecondOperand = false;
        }
        if (!currentInput.toString().contains(".")) {
            if (currentInput.length() == 0) currentInput.append("0");
            currentInput.append(".");
            tvResult.setText(currentInput.toString());
        }
    }

    private void setOperator(String op) {
        if (currentInput.length() == 0 && operator.isEmpty()) return;

        // Chain operators: compute previous step first
        if (!operator.isEmpty() && !awaitingSecondOperand && currentInput.length() > 0) {
            calculateResult();
        }

        try {
            firstOperand = Double.parseDouble(
                    currentInput.length() > 0 ? currentInput.toString() : tvResult.getText().toString()
            );
        } catch (NumberFormatException e) {
            firstOperand = 0;
        }

        operator = op;
        awaitingSecondOperand = true;
        tvExpression.setText(engine.formatResult(firstOperand) + " " + op);
    }

    private void calculateResult() {
        if (operator.isEmpty() || (currentInput.length() == 0 && !resultShown)) return;

        try {
            secondOperand = Double.parseDouble(
                    currentInput.length() > 0 ? currentInput.toString() : tvResult.getText().toString()
            );
        } catch (NumberFormatException e) {
            showError("Invalid input");
            return;
        }

        double result;
        try {
            switch (operator) {
                case "+":   result = engine.add(firstOperand, secondOperand);                           break;
                case "-":   result = engine.subtract(firstOperand, secondOperand);                     break;
                case "×":   result = engine.multiply(firstOperand, secondOperand);                     break;
                case "÷":   result = engine.divide(firstOperand, secondOperand);                       break;
                case "^":   result = engine.power(firstOperand, secondOperand);                        break;
                case "nPr": result = engine.permutation((int)firstOperand, (int)secondOperand);        break;
                case "nCr": result = engine.combination((int)firstOperand, (int)secondOperand);        break;
                default:    return;
            }
        } catch (ArithmeticException e) {
            showError(e.getMessage());
            return;
        }

        tvExpression.setText(engine.formatResult(firstOperand) + " " + operator + " " +
                engine.formatResult(secondOperand) + " =");
        tvResult.setText(engine.formatResult(result));

        currentInput.setLength(0);
        firstOperand  = result;
        operator      = "";
        resultShown   = true;
        awaitingSecondOperand = false;
    }

    private void clearAll() {
        currentInput.setLength(0);
        firstOperand  = 0;
        secondOperand = 0;
        operator      = "";
        resultShown   = false;
        awaitingSecondOperand = false;
        tvResult.setText("0");
        tvExpression.setText("");
    }

    private void toggleSign() {
        if (currentInput.length() == 0) return;
        try {
            double val = Double.parseDouble(currentInput.toString()) * -1;
            currentInput.setLength(0);
            currentInput.append(engine.formatResult(val));
            tvResult.setText(currentInput.toString());
        } catch (NumberFormatException ignored) {}
    }

    private void applyPercent() {
        if (currentInput.length() == 0) return;
        try {
            double val = engine.percent(Double.parseDouble(currentInput.toString()));
            currentInput.setLength(0);
            currentInput.append(engine.formatResult(val));
            tvResult.setText(currentInput.toString());
        } catch (NumberFormatException ignored) {}
    }

    // ─────────────────────────────────────────────────────────────────────────
    // SCIENTIFIC PANEL
    // ─────────────────────────────────────────────────────────────────────────

    private void setupScientificButtons() {
        // Mirror digit/operator buttons in the scientific panel
        int[] sciDigitIds = {R.id.btnSci0,R.id.btnSci1,R.id.btnSci2,R.id.btnSci3,
                R.id.btnSci4,R.id.btnSci5,R.id.btnSci6,R.id.btnSci7,
                R.id.btnSci8,R.id.btnSci9};
        String[] sciDigits = {"0","1","2","3","4","5","6","7","8","9"};
        for (int i = 0; i < sciDigitIds.length; i++) {
            final String digit = sciDigits[i];
            findViewById(sciDigitIds[i]).setOnClickListener(v -> appendDigit(digit));
        }
        findViewById(R.id.btnSciDot).setOnClickListener(v  -> appendDecimal());
        findViewById(R.id.btnSciAdd).setOnClickListener(v  -> setOperator("+"));
        findViewById(R.id.btnSciSub).setOnClickListener(v  -> setOperator("-"));
        findViewById(R.id.btnSciMul).setOnClickListener(v  -> setOperator("×"));
        findViewById(R.id.btnSciDiv).setOnClickListener(v  -> setOperator("÷"));
        findViewById(R.id.btnSciEq).setOnClickListener(v   -> calculateResult());
        findViewById(R.id.btnSciClear).setOnClickListener(v -> clearAll());

        // Trig
        findViewById(R.id.btnSin).setOnClickListener(v  -> applySingle("sin"));
        findViewById(R.id.btnCos).setOnClickListener(v  -> applySingle("cos"));
        findViewById(R.id.btnTan).setOnClickListener(v  -> applySingle("tan"));
        findViewById(R.id.btnAsin).setOnClickListener(v -> applySingle("asin"));
        findViewById(R.id.btnAcos).setOnClickListener(v -> applySingle("acos"));
        findViewById(R.id.btnAtan).setOnClickListener(v -> applySingle("atan"));

        // Hyperbolic
        findViewById(R.id.btnSinh).setOnClickListener(v -> applySingle("sinh"));
        findViewById(R.id.btnCosh).setOnClickListener(v -> applySingle("cosh"));
        findViewById(R.id.btnTanh).setOnClickListener(v -> applySingle("tanh"));

        // Log / Exp
        findViewById(R.id.btnLog).setOnClickListener(v -> applySingle("log"));
        findViewById(R.id.btnLn).setOnClickListener(v  -> applySingle("ln"));
        findViewById(R.id.btnExp).setOnClickListener(v -> applySingle("exp"));

        // Power / Root
        findViewById(R.id.btnSquare).setOnClickListener(v     -> applySingle("square"));
        findViewById(R.id.btnCube).setOnClickListener(v       -> applySingle("cube"));
        findViewById(R.id.btnSqrt).setOnClickListener(v       -> applySingle("sqrt"));
        findViewById(R.id.btnCbrt).setOnClickListener(v       -> applySingle("cbrt"));
        findViewById(R.id.btnReciprocal).setOnClickListener(v -> applySingle("reciprocal"));
        findViewById(R.id.btnAbs).setOnClickListener(v        -> applySingle("abs"));

        // xʸ — stores firstOperand then waits for exponent via "="
        findViewById(R.id.btnPow).setOnClickListener(v -> setOperator("^"));

        // Constants
        findViewById(R.id.btnPi).setOnClickListener(v -> setConstant(Math.PI, "π"));
        findViewById(R.id.btnE).setOnClickListener(v  -> setConstant(Math.E,  "e"));

        // Combinatorics (nPr / nCr use the same two-operand flow)
        findViewById(R.id.btnFactorial).setOnClickListener(v   -> applySingle("factorial"));
        findViewById(R.id.btnPermutation).setOnClickListener(v -> setOperator("nPr"));
        findViewById(R.id.btnCombination).setOnClickListener(v -> setOperator("nCr"));
    }

    /**
     * Applies a single-argument scientific function to the current display value.
     */
    private void applySingle(String fn) {
        double val = getCurrentValue();
        double result;
        String label;

        try {
            switch (fn) {
                case "sin":        result = engine.sin(val);        label = "sin(" + fmt(val) + ")";  break;
                case "cos":        result = engine.cos(val);        label = "cos(" + fmt(val) + ")";  break;
                case "tan":        result = engine.tan(val);        label = "tan(" + fmt(val) + ")";  break;
                case "asin":       result = engine.asin(val);       label = "sin⁻¹(" + fmt(val) + ")"; break;
                case "acos":       result = engine.acos(val);       label = "cos⁻¹(" + fmt(val) + ")"; break;
                case "atan":       result = engine.atan(val);       label = "tan⁻¹(" + fmt(val) + ")"; break;
                case "sinh":       result = engine.sinh(val);       label = "sinh(" + fmt(val) + ")"; break;
                case "cosh":       result = engine.cosh(val);       label = "cosh(" + fmt(val) + ")"; break;
                case "tanh":       result = engine.tanh(val);       label = "tanh(" + fmt(val) + ")"; break;
                case "log":        result = engine.log10(val);      label = "log(" + fmt(val) + ")";  break;
                case "ln":         result = engine.ln(val);         label = "ln(" + fmt(val) + ")";   break;
                case "exp":        result = engine.exp(val);        label = "e^(" + fmt(val) + ")";   break;
                case "square":     result = engine.square(val);     label = fmt(val) + "²";           break;
                case "cube":       result = engine.cube(val);       label = fmt(val) + "³";           break;
                case "sqrt":       result = engine.sqrt(val);       label = "√(" + fmt(val) + ")";    break;
                case "cbrt":       result = engine.cbrt(val);       label = "∛(" + fmt(val) + ")";    break;
                case "reciprocal": result = engine.reciprocal(val); label = "1/" + fmt(val);          break;
                case "abs":        result = engine.absolute(val);   label = "|" + fmt(val) + "|";     break;
                case "factorial":
                    long f = engine.factorial((int) val);
                    label = fmt(val) + "!";
                    tvExpression.setText(label + " =");
                    tvResult.setText(String.valueOf(f));
                    setCurrentValue(f);
                    return;
                default: return;
            }
        } catch (ArithmeticException e) {
            showError(e.getMessage());
            return;
        }

        tvExpression.setText(label + " =");
        tvResult.setText(engine.formatResult(result));
        setCurrentValue(result);
    }

    /** Handle two-operand scientific functions (pow, nPr, nCr) */
    @Override
    protected void onResume() {
        super.onResume();
        // Override operator handling for ^ / nPr / nCr in calculateResult()
    }

    // Extend calculateResult to handle scientific operators
    // We override setOperator to also handle ^ nPr nCr — they go through the
    // same firstOperand → operator → secondOperand → "=" flow as + - × ÷.
    // We just need calculateResult to know about them:
    //
    // (Already handled via the switch in calculateResult — we add cases below.)

    private void setConstant(double value, String symbol) {
        currentInput.setLength(0);
        currentInput.append(engine.formatResult(value));
        tvResult.setText(symbol);
        tvExpression.setText("");
        resultShown = false;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // MATRIX PANEL
    // ─────────────────────────────────────────────────────────────────────────

    private void setupMatrixButtons() {
        TextView matResult = findViewById(R.id.tvMatrixResult);

        findViewById(R.id.btnMatAdd).setOnClickListener(v -> {
            double[][] A = readMatrixA(), B = readMatrixB();
            if (A == null || B == null) return;
            matResult.setText("A + B =\n" + engine.matrixToString(engine.matAdd(A, B)));
        });

        findViewById(R.id.btnMatSub).setOnClickListener(v -> {
            double[][] A = readMatrixA(), B = readMatrixB();
            if (A == null || B == null) return;
            matResult.setText("A - B =\n" + engine.matrixToString(engine.matSubtract(A, B)));
        });

        findViewById(R.id.btnMatMul).setOnClickListener(v -> {
            double[][] A = readMatrixA(), B = readMatrixB();
            if (A == null || B == null) return;
            matResult.setText("A × B =\n" + engine.matrixToString(engine.matMultiply(A, B)));
        });

        findViewById(R.id.btnMatDet).setOnClickListener(v -> {
            double[][] A = readMatrixA();
            if (A == null) return;
            double det = engine.matDeterminant2x2(A);
            matResult.setText("det(A) = " + engine.formatResult(det));
        });

        findViewById(R.id.btnMatTrans).setOnClickListener(v -> {
            double[][] A = readMatrixA();
            if (A == null) return;
            matResult.setText("Aᵀ =\n" + engine.matrixToString(engine.matTranspose(A)));
        });
    }

    private double[][] readMatrixA() {
        try {
            return new double[][] {
                    {parseField(R.id.matA11), parseField(R.id.matA12)},
                    {parseField(R.id.matA21), parseField(R.id.matA22)}
            };
        } catch (Exception e) {
            showError("Fill in all Matrix A fields");
            return null;
        }
    }

    private double[][] readMatrixB() {
        try {
            return new double[][] {
                    {parseField(R.id.matB11), parseField(R.id.matB12)},
                    {parseField(R.id.matB21), parseField(R.id.matB22)}
            };
        } catch (Exception e) {
            showError("Fill in all Matrix B fields");
            return null;
        }
    }

    private double parseField(int id) {
        String text = ((EditText) findViewById(id)).getText().toString().trim();
        if (text.isEmpty()) throw new NumberFormatException("empty");
        return Double.parseDouble(text);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // STATS PANEL
    // ─────────────────────────────────────────────────────────────────────────

    private void setupStatButtons() {
        TextView statResult = findViewById(R.id.tvStatResult);
        EditText input      = findViewById(R.id.etStatInput);

        View.OnClickListener statListener = v -> {
            double[] data = parseStatInput(input);
            if (data == null) return;

            int id = v.getId();
            String label, value;

            if      (id == R.id.btnStatMean)     { label = "Mean";     value = fmt(engine.mean(data)); }
            else if (id == R.id.btnStatMedian)   { label = "Median";   value = fmt(engine.median(data)); }
            else if (id == R.id.btnStatMode)     { label = "Mode";     value = engine.mode(data); }
            else if (id == R.id.btnStatStdDev)   { label = "Std Dev";  value = fmt(engine.stdDev(data)); }
            else if (id == R.id.btnStatVariance) { label = "Variance"; value = fmt(engine.variance(data)); }
            else if (id == R.id.btnStatSum)      { label = "Sum";      value = fmt(engine.sum(data)); }
            else if (id == R.id.btnStatMin)      { label = "Min";      value = fmt(engine.min(data)); }
            else if (id == R.id.btnStatMax)      { label = "Max";      value = fmt(engine.max(data)); }
            else if (id == R.id.btnStatRange)    { label = "Range";    value = fmt(engine.range(data)); }
            else return;

            statResult.setText(label + " = " + value);
        };

        int[] statBtnIds = {
                R.id.btnStatMean, R.id.btnStatMedian, R.id.btnStatMode,
                R.id.btnStatStdDev, R.id.btnStatVariance, R.id.btnStatSum,
                R.id.btnStatMin, R.id.btnStatMax, R.id.btnStatRange
        };
        for (int id : statBtnIds) findViewById(id).setOnClickListener(statListener);
    }

    private double[] parseStatInput(EditText input) {
        try {
            String text = input.getText().toString().trim();
            if (text.isEmpty()) { showError("Enter numbers separated by commas"); return null; }
            return engine.parseDataset(text);
        } catch (NumberFormatException e) {
            showError("Invalid data — use numbers separated by commas");
            return null;
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // SHARED HELPERS
    // ─────────────────────────────────────────────────────────────────────────

    /** Get the numeric value currently shown on the display */
    private double getCurrentValue() {
        try {
            String text = currentInput.length() > 0
                    ? currentInput.toString()
                    : tvResult.getText().toString();
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** Update state and display after a single-arg operation */
    private void setCurrentValue(double value) {
        currentInput.setLength(0);
        currentInput.append(engine.formatResult(value));
        resultShown = true;
    }

    private String fmt(double v) { return engine.formatResult(v); }

    private void showError(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        tvResult.setText("Error");
        currentInput.setLength(0);
    }
}