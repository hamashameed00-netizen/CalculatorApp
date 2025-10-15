package com.example.calculatorapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {
    private TextView tvDisplay;
    private StringBuilder currentInput = new StringBuilder();
    private Double operand = null;
    private String pendingOperator = null;
    private static final DecimalFormat outputFormat = new DecimalFormat("0.##########");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        tvDisplay = findViewById(R.id.tvDisplay);

        int[] digitButtons = {
                R.id.btn_0, R.id.btn_1, R.id.btn_2, R.id.btn_3, R.id.btn_4,
                R.id.btn_5, R.id.btn_6, R.id.btn_7, R.id.btn_8, R.id.btn_9, R.id.btn_dot
        };
        for (int id : digitButtons) findViewById(id).setOnClickListener(this);

        int[] opButtons = {
                R.id.btn_plus, R.id.btn_minus, R.id.btn_mul, R.id.btn_div,
                R.id.btn_equals, R.id.btn_clear, R.id.btn_back, R.id.btn_sign, R.id.btn_sqrt
        };
        for (int id : opButtons) findViewById(id).setOnClickListener(this);

        updateDisplay("0");
    }

    private void updateDisplay(String text) {
        tvDisplay.setText(text);
    }

    private String getDisplayText() {
        return tvDisplay.getText().toString();
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();

        if (id == R.id.btn_0 || id == R.id.btn_1 || id == R.id.btn_2 || id == R.id.btn_3 ||
                id == R.id.btn_4 || id == R.id.btn_5 || id == R.id.btn_6 || id == R.id.btn_7 ||
                id == R.id.btn_8 || id == R.id.btn_9 || id == R.id.btn_dot) {
            String value = ((Button) v).getText().toString();
            appendInput(value);
            return;
        }

        if (id == R.id.btn_clear) {
            clearAll();
        } else if (id == R.id.btn_back) {
            doBack();
        } else if (id == R.id.btn_sign) {
            toggleSign();
        } else if (id == R.id.btn_sqrt) {
            doSqrt();
        } else if (id == R.id.btn_plus) {
            setOperator("+");
        } else if (id == R.id.btn_minus) {
            setOperator("-");
        } else if (id == R.id.btn_mul) {
            setOperator("*");
        } else if (id == R.id.btn_div) {
            setOperator("/");
        } else if (id == R.id.btn_equals) {
            doEquals();
        } else {
            // no-op
        }
    }

    private void appendInput(String s) {
        if (s.equals(".") && currentInput.toString().contains(".")) return;
        if (currentInput.length() == 1 && currentInput.charAt(0) == '0' && !s.equals(".")) currentInput.setLength(0);
        currentInput.append(s);
        updateDisplay(currentInput.toString());
    }

    private void clearAll() {
        currentInput.setLength(0);
        operand = null;
        pendingOperator = null;
        updateDisplay("0");
    }

    private void doBack() {
        if (currentInput.length() > 0) {
            currentInput.deleteCharAt(currentInput.length() - 1);
            if (currentInput.length() == 0) updateDisplay("0");
            else updateDisplay(currentInput.toString());
        } else updateDisplay("0");
    }

    private void toggleSign() {
        if (currentInput.length() == 0) {
            String disp = getDisplayText();
            if (disp.equals("0")) return;
            if (disp.startsWith("-")) updateDisplay(disp.substring(1));
            else updateDisplay("-" + disp);
            currentInput = new StringBuilder(getDisplayText());
            return;
        }
        if (currentInput.charAt(0) == '-') currentInput.deleteCharAt(0);
        else currentInput.insert(0, '-');
        updateDisplay(currentInput.toString());
    }

    private void doSqrt() {
        String valueStr = (currentInput.length() > 0) ? currentInput.toString() : getDisplayText();
        try {
            double val = Double.parseDouble(valueStr);
            if (val < 0) {
                Toast.makeText(this, "Cannot take square root of negative number", Toast.LENGTH_SHORT).show();
                return;
            }
            double res = Math.sqrt(val);
            currentInput = new StringBuilder(outputFormat.format(res));
            updateDisplay(currentInput.toString());
            pendingOperator = null;
            operand = null;
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid input", Toast.LENGTH_SHORT).show();
        }
    }

    private void setOperator(String op) {
        if (pendingOperator != null && currentInput.length() > 0) {
            if (!computePending()) return;
        } else if (operand == null && currentInput.length() > 0) {
            try {
                operand = Double.parseDouble(currentInput.toString());
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid number", Toast.LENGTH_SHORT).show();
                return;
            }
        }
        pendingOperator = op;
        currentInput.setLength(0);
    }

    private void doEquals() {
        if (pendingOperator == null) return;
        if (!computePending()) return;
        currentInput = new StringBuilder(outputFormat.format(operand));
        updateDisplay(currentInput.toString());
        pendingOperator = null;
        operand = null;
    }

    private boolean computePending() {
        if (currentInput.length() == 0) return false;
        try {
            double right = Double.parseDouble(currentInput.toString());
            if (pendingOperator == null) return false;
            if (pendingOperator.equals("+")) {
                operand = (operand == null) ? right : operand + right;
            } else if (pendingOperator.equals("-")) {
                operand = (operand == null) ? right : operand - right;
            } else if (pendingOperator.equals("*")) {
                operand = (operand == null) ? right : operand * right;
            } else if (pendingOperator.equals("/")) {
                if (right == 0.0) {
                    Toast.makeText(this, "Cannot divide by zero", Toast.LENGTH_SHORT).show();
                    return false;
                }
                operand = (operand == null) ? right : operand / right;
            } else {
                return false;
            }
            updateDisplay(outputFormat.format(operand));
            currentInput.setLength(0);
            return true;
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid number", Toast.LENGTH_SHORT).show();
            return false;
        }
    }
}
