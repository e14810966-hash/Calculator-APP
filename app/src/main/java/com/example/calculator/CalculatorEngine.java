package com.example.calculator;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * CalculatorEngine
 * ----------------
 * Handles all math logic separately from the UI.
 * This keeps MainActivity clean and makes the logic easy to test.
 */
public class CalculatorEngine {

    // ─────────────────────────────────────────────
    // BASIC ARITHMETIC
    // ─────────────────────────────────────────────

    public double add(double a, double b) { return a + b; }
    public double subtract(double a, double b) { return a - b; }
    public double multiply(double a, double b) { return a * b; }

    public double divide(double a, double b) {
        if (b == 0) throw new ArithmeticException("Cannot divide by zero");
        return a / b;
    }

    public double percent(double a) { return a / 100.0; }
    public double reciprocal(double a) {
        if (a == 0) throw new ArithmeticException("Cannot divide by zero");
        return 1.0 / a;
    }
    public double absolute(double a) { return Math.abs(a); }

    // ─────────────────────────────────────────────
    // POWER & ROOT
    // ─────────────────────────────────────────────

    public double square(double a)   { return Math.pow(a, 2); }
    public double cube(double a)     { return Math.pow(a, 3); }
    public double power(double a, double b) { return Math.pow(a, b); }
    public double sqrt(double a) {
        if (a < 0) throw new ArithmeticException("Cannot take sqrt of negative number");
        return Math.sqrt(a);
    }
    public double cbrt(double a)     { return Math.cbrt(a); }

    // ─────────────────────────────────────────────
    // LOGARITHM & EXPONENTIAL
    // ─────────────────────────────────────────────

    public double log10(double a) {
        if (a <= 0) throw new ArithmeticException("log undefined for non-positive values");
        return Math.log10(a);
    }
    public double ln(double a) {
        if (a <= 0) throw new ArithmeticException("ln undefined for non-positive values");
        return Math.log(a);
    }
    public double exp(double a) { return Math.exp(a); }

    // ─────────────────────────────────────────────
    // TRIGONOMETRIC (input in degrees)
    // ─────────────────────────────────────────────

    public double sin(double deg)  { return Math.sin(Math.toRadians(deg)); }
    public double cos(double deg)  { return Math.cos(Math.toRadians(deg)); }
    public double tan(double deg)  { return Math.tan(Math.toRadians(deg)); }

    public double asin(double a) {
        if (a < -1 || a > 1) throw new ArithmeticException("asin domain: [-1, 1]");
        return Math.toDegrees(Math.asin(a));
    }
    public double acos(double a) {
        if (a < -1 || a > 1) throw new ArithmeticException("acos domain: [-1, 1]");
        return Math.toDegrees(Math.acos(a));
    }
    public double atan(double a)   { return Math.toDegrees(Math.atan(a)); }

    // ─────────────────────────────────────────────
    // HYPERBOLIC
    // ─────────────────────────────────────────────

    public double sinh(double a)   { return Math.sinh(a); }
    public double cosh(double a)   { return Math.cosh(a); }
    public double tanh(double a)   { return Math.tanh(a); }

    // ─────────────────────────────────────────────
    // COMBINATORICS
    // ─────────────────────────────────────────────

    public long factorial(int n) {
        if (n < 0)  throw new ArithmeticException("Factorial undefined for negatives");
        if (n > 20) throw new ArithmeticException("Value too large (max 20!)");
        long result = 1;
        for (int i = 2; i <= n; i++) result *= i;
        return result;
    }

    /** nPr = n! / (n-r)! */
    public long permutation(int n, int r) {
        if (r > n || r < 0) throw new ArithmeticException("Invalid nPr: need 0 ≤ r ≤ n");
        return factorial(n) / factorial(n - r);
    }

    /** nCr = n! / (r! × (n-r)!) */
    public long combination(int n, int r) {
        if (r > n || r < 0) throw new ArithmeticException("Invalid nCr: need 0 ≤ r ≤ n");
        return factorial(n) / (factorial(r) * factorial(n - r));
    }

    // ─────────────────────────────────────────────
    // MATRIX OPERATIONS (2×2)
    // ─────────────────────────────────────────────

    /** Add two 2×2 matrices */
    public double[][] matAdd(double[][] A, double[][] B) {
        int n = A.length;
        double[][] result = new double[n][n];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                result[i][j] = A[i][j] + B[i][j];
        return result;
    }

    /** Subtract B from A */
    public double[][] matSubtract(double[][] A, double[][] B) {
        int n = A.length;
        double[][] result = new double[n][n];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                result[i][j] = A[i][j] - B[i][j];
        return result;
    }

    /** Multiply two n×n matrices */
    public double[][] matMultiply(double[][] A, double[][] B) {
        int n = A.length;
        double[][] result = new double[n][n];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                for (int k = 0; k < n; k++)
                    result[i][j] += A[i][k] * B[k][j];
        return result;
    }

    /** Determinant of a 2×2 matrix: ad - bc */
    public double matDeterminant2x2(double[][] A) {
        return A[0][0] * A[1][1] - A[0][1] * A[1][0];
    }

    /** Transpose a 2×2 matrix */
    public double[][] matTranspose(double[][] A) {
        int n = A.length;
        double[][] result = new double[n][n];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                result[i][j] = A[j][i];
        return result;
    }

    /** Format a 2×2 matrix as a readable string */
    public String matrixToString(double[][] m) {
        StringBuilder sb = new StringBuilder();
        for (double[] row : m) {
            sb.append("[ ");
            for (double val : row) {
                // Show as integer if whole number, otherwise 4 decimal places
                if (val == Math.floor(val) && !Double.isInfinite(val))
                    sb.append((long) val).append("  ");
                else
                    sb.append(String.format("%.4f", val)).append("  ");
            }
            sb.append("]\n");
        }
        return sb.toString().trim();
    }

    // ─────────────────────────────────────────────
    // STATISTICS
    // ─────────────────────────────────────────────

    public double mean(double[] data) {
        double sum = 0;
        for (double d : data) sum += d;
        return sum / data.length;
    }

    public double median(double[] data) {
        double[] sorted = Arrays.copyOf(data, data.length);
        Arrays.sort(sorted);
        int mid = sorted.length / 2;
        return (sorted.length % 2 == 0)
                ? (sorted[mid - 1] + sorted[mid]) / 2.0
                : sorted[mid];
    }

    /** Returns the most frequent value(s) */
    public String mode(double[] data) {
        Map<Double, Integer> freq = new HashMap<>();
        for (double d : data) freq.put(d, freq.getOrDefault(d, 0) + 1);
        int maxFreq = Collections.max(freq.values());
        List<Double> modes = new ArrayList<>();
        for (Map.Entry<Double, Integer> e : freq.entrySet())
            if (e.getValue() == maxFreq) modes.add(e.getKey());
        Collections.sort(modes);
        if (modes.size() == data.length) return "No mode";
        return modes.toString().replace("[", "").replace("]", "");
    }

    /** Population variance */
    public double variance(double[] data) {
        double m = mean(data);
        double sum = 0;
        for (double d : data) sum += Math.pow(d - m, 2);
        return sum / data.length;
    }

    /** Population standard deviation */
    public double stdDev(double[] data) {
        return Math.sqrt(variance(data));
    }

    public double sum(double[] data) {
        double s = 0;
        for (double d : data) s += d;
        return s;
    }

    public double min(double[] data) {
        double m = data[0];
        for (double d : data) if (d < m) m = d;
        return m;
    }

    public double max(double[] data) {
        double m = data[0];
        for (double d : data) if (d > m) m = d;
        return m;
    }

    public double range(double[] data) {
        return max(data) - min(data);
    }

    // ─────────────────────────────────────────────
    // UTILITY
    // ─────────────────────────────────────────────

    /** Parse comma-separated input into a double array */
    public double[] parseDataset(String input) {
        String[] parts = input.trim().split("[,\\s]+");
        double[] data = new double[parts.length];
        for (int i = 0; i < parts.length; i++) {
            data[i] = Double.parseDouble(parts[i].trim());
        }
        return data;
    }

    /** Format a result number cleanly (remove ".0" for whole numbers) */
    public String formatResult(double value) {
        if (Double.isNaN(value)) return "Error";
        if (Double.isInfinite(value)) return value > 0 ? "∞" : "-∞";
        if (value == Math.floor(value) && Math.abs(value) < 1e15)
            return String.valueOf((long) value);
        return String.valueOf(value);
    }
}