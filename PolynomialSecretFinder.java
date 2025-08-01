import java.io.*;
import java.util.*;
import java.math.BigInteger;
import org.json.JSONObject;

public class PolynomialSecretFinder {

    // Decode large numbers from any base into BigInteger
    public static BigInteger decodeValue(String value, int base) {
        return new BigInteger(value, base);
    }

    // Compute C = P(0) using Lagrange interpolation exactly
    public static BigInteger lagrangeConstant(List<Integer> xs, List<BigInteger> ys, int k) {
        BigInteger result = BigInteger.ZERO;

        for (int i = 0; i < k; i++) {
            BigInteger term = ys.get(i); // y_i
            BigInteger num = BigInteger.ONE;
            BigInteger den = BigInteger.ONE;

            for (int j = 0; j < k; j++) {
                if (i != j) {
                    // num *= (0 - xj) = (-xj)
                    num = num.multiply(BigInteger.ZERO.subtract(BigInteger.valueOf(xs.get(j))));
                    // den *= (xi - xj)
                    den = den.multiply(BigInteger.valueOf(xs.get(i) - xs.get(j)));
                }
            }

            // term *= num/den
            BigInteger denInv = den; // Since we are working over integers, we must divide at the end
            BigInteger termValue = term.multiply(num).divide(denInv);
            result = result.add(termValue);
        }

        return result;
    }

    public static void main(String[] args) throws Exception {
        // Read JSON from file
        String jsonText = new String(java.nio.file.Files.readAllBytes(
                java.nio.file.Paths.get("testcase.json")
        ));
        JSONObject json = new JSONObject(jsonText);

        JSONObject keysObj = json.getJSONObject("keys");
        int n = keysObj.getInt("n");
        int k = keysObj.getInt("k");

        // Store decoded points
        List<Integer> xs = new ArrayList<>();
        List<BigInteger> ys = new ArrayList<>();

        for (String key : json.keySet()) {
            if (!key.equals("keys")) {
                JSONObject point = json.getJSONObject(key);
                int x = Integer.parseInt(key);
                int base = Integer.parseInt(point.getString("base"));
                String valueStr = point.getString("value");
                BigInteger y = decodeValue(valueStr, base);
                xs.add(x);
                ys.add(y);
            }
        }

        // Take only first k points
        List<Integer> xsSub = xs.subList(0, k);
        List<BigInteger> ysSub = ys.subList(0, k);

        // Compute secret C exactly
        BigInteger secret = lagrangeConstant(xsSub, ysSub, k);
        System.out.println("Secret (C): " + secret);
    }
}
