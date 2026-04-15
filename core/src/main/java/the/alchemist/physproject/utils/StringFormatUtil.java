package the.alchemist.physproject.utils;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

public class StringFormatUtil {
    public static String formatDecimals(double value, int decimalPlaces) {
        double pow = Math.pow(10, decimalPlaces);

        long scaled = Math.round(value * pow);
        long whole = scaled / (long)pow;
        long frac = Math.abs(scaled % (long)pow);

        String fracStr = Long.toString(frac);
        while (fracStr.length() < decimalPlaces) {
            fracStr = "0" + fracStr;
        }

        return whole + "." + fracStr;
    }

    public static String sciSig(double v, int sigFigs) {
        if (sigFigs < 1) throw new IllegalArgumentException("sigFigs must be >= 1");

        // Edge cases
        if (Double.isNaN(v)) return "Undefined (NaN)";
        if (Double.isInfinite(v)) return v > 0 ? "Infinity" : "-Infinity";
        if (v == 0.0) {
            if (sigFigs == 1) {
                return "0E0";
            } else {
                String sum = "0.";
                for (int i = 2; i < sigFigs; i++) {
                    sum = sum + "0";
                }
                return sum + "E0";
            }
        }

        String sign = v < 0 ? "-" : "";
        v = Math.abs(v);

        int exp = (int)Math.floor(Math.log10(v));

        double m = v / Math.pow(10, exp);

        long pow = (long)Math.pow(10, sigFigs - 1);
        long scaled = Math.round(m * pow);

        if (scaled >= pow * 10) {
            scaled /= 10;
            exp += 1;
        }

        long whole = scaled / (long)pow;
        long frac  = scaled % (long)pow;

        String fracStr = Long.toString(frac);
        while (fracStr.length() < sigFigs - 1) {
            fracStr = "0" + fracStr;
        }

        String mantissa = (sigFigs == 1)
            ? Long.toString(whole)
            : whole + "." + fracStr;

        return sign + mantissa + "E" + exp;
    }
}
