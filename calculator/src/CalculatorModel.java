public class CalculatorModel {

    private String displayText = "0";
    private String historyText = "";

    private double currentValue = 0;      
    private double memoryValue = 0;       
    private String pendingOp = null;      
    private boolean startNewNumber = true;
    private boolean errorState = false;

    public void pressDigit(char d) {
        if (errorState) clearAllInternal();

        if (startNewNumber) {
            displayText = "";
            startNewNumber = false;
        }
        if ("0".equals(displayText)) {
            displayText = String.valueOf(d);
        } else {
            displayText += d;
        }
    }

    public void pressDot() {
        if (errorState) clearAllInternal();

        if (startNewNumber) {
            displayText = "0";
            startNewNumber = false;
        }
        if (!displayText.contains(".")) {
            displayText += ".";
        }
    }

    public void pressSign() {
        if (errorState) return;
        if ("0".equals(displayText) || "错误".equals(displayText)) return;
        if (displayText.startsWith("-")) {
            displayText = displayText.substring(1);
        } else {
            displayText = "-" + displayText;
        }
    }

    public void pressOperator(String rawOp) {
        if (errorState) return;

        double value = getDisplayValue();
        if (pendingOp == null) {
            currentValue = value;
        } else if (!startNewNumber) {
            currentValue = applyOp(pendingOp, currentValue, value);
        }

        pendingOp = normalizeOp(rawOp);
        startNewNumber = true;

        historyText = formatNumber(currentValue) + " " + displayOpSymbol(rawOp);
        displayText = formatNumber(currentValue);
    }

    public void pressEqual() {
        if (errorState || pendingOp == null) return;

        double right = getDisplayValue();
        double left = currentValue;
        currentValue = applyOp(pendingOp, currentValue, right);

        historyText = formatNumber(left) + " " +
                displayOpSymbolByNormalized(pendingOp) + " " +
                formatNumber(right) + " =";

        displayText = formatNumber(currentValue);
        pendingOp = null;
        startNewNumber = true;
    }

    public void pressC() {
        clearAllInternal();
    }

    public void pressCE() {
        if (errorState) {
            clearAllInternal();
        } else {
            displayText = "0";
            startNewNumber = true;
        }
    }

    public void pressBackspace() {
        if (errorState || startNewNumber) return;
        if (displayText.length() <= 1 || (displayText.length() == 2 && displayText.startsWith("-"))) {
            displayText = "0";
            startNewNumber = true;
        } else {
            displayText = displayText.substring(0, displayText.length() - 1);
        }
    }

    public void pressUnary(String type) {
        if (errorState) return;
        double v = getDisplayValue();

        switch (type) {
            case "reciprocal" -> {
                if (Math.abs(v) < 1e-12) {
                    setError();
                    return;
                }
                double res = 1.0 / v;
                historyText = "1 / (" + formatNumber(v) + ")";
                displayText = formatNumber(res);
            }
            case "square" -> {
                double res = v * v;
                historyText = "sqr(" + formatNumber(v) + ")";
                displayText = formatNumber(res);
            }
            case "sqrt" -> {
                if (v < 0) {
                    setError();
                    return;
                }
                double res = Math.sqrt(v);
                historyText = "√(" + formatNumber(v) + ")";
                displayText = formatNumber(res);
            }
        }
        startNewNumber = true;
    }

    public void pressPercent() {
        if (errorState || pendingOp == null) return;
        double base = currentValue;
        double p = getDisplayValue();
        double res = base * p / 100.0;
        historyText = formatNumber(base) + " " +
                displayOpSymbolByNormalized(pendingOp) + " " +
                formatNumber(p) + "%";
        displayText = formatNumber(res);
        startNewNumber = true;
    }

    public void pressMC() {
        memoryValue = 0.0;
    }

    public void pressMR() {
        if (errorState) return;
        displayText = formatNumber(memoryValue);
        startNewNumber = true;
    }

    public void pressMPlus() {
        if (errorState) return;
        memoryValue += getDisplayValue();
    }

    public void pressMMinus() {
        if (errorState) return;
        memoryValue -= getDisplayValue();
    }

    public void pressMS() {
        if (errorState) return;
        memoryValue = getDisplayValue();
    }

    public String getDisplayText() {
        return displayText;
    }

    public String getHistoryText() {
        return historyText;
    }

    private void clearAllInternal() {
        currentValue = 0;
        memoryValue = 0;
        pendingOp = null;
        startNewNumber = true;
        errorState = false;
        displayText = "0";
        historyText = "";
    }

    private double getDisplayValue() {
        if ("错误".equals(displayText)) return 0;
        return Double.parseDouble(displayText);
    }

    private String normalizeOp(String s) {
        return switch (s) {
            case "−" -> "-";
            case "×" -> "*";
            case "÷" -> "/";
            default -> s;
        };
    }

    private String displayOpSymbol(String raw) {
        return raw;
    }

    private String displayOpSymbolByNormalized(String op) {
        return switch (op) {
            case "-" -> "−";
            case "*" -> "×";
            case "/" -> "÷";
            default -> op;
        };
    }

    private String formatNumber(double v) {
        long lv = (long) v;
        if (Math.abs(v - lv) < 1e-10) {
            return String.valueOf(lv);
        } else {
            return String.valueOf(v);
        }
    }

    private void setError() {
        displayText = "错误";
        errorState = true;
    }

    private double applyOp(String op, double a, double b) {
        return switch (op) {
            case "+" -> a + b;
            case "-" -> a - b;
            case "*" -> a * b;
            case "/" -> {
                if (Math.abs(b) < 1e-12) {
                    setError();
                    yield 0;
                }
                double r = a / b;
                if (Double.isNaN(r) || Double.isInfinite(r)) {
                    setError();
                    yield 0;
                }
                yield r;
            }
            default -> b;
        };
    }
}
