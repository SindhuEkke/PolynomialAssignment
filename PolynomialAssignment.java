import org.json.JSONObject;

import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class PolynomialAssignment {

    public static void main(String[] args) {
        try {
            // Process first file
            BigInteger secret1 = processFile("input.json");
            System.out.println("Secret from input1.json: " + secret1);

            // Process second file
            BigInteger secret2 = processFile("input2.json");
            System.out.println("Secret from input2.json: " + secret2);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Function to process a file and return the constant term (secret)
    private static BigInteger processFile(String filename) throws Exception {
        String content = new String(Files.readAllBytes(Paths.get(filename)));
        JSONObject root = new JSONObject(content);

        JSONObject keysObject = root.getJSONObject("keys");
        int k = keysObject.getInt("k");

        List<BigInteger> xList = new ArrayList<>();
        List<BigInteger> yList = new ArrayList<>();

        for (String key : root.keySet()) {
            if (key.equals("keys")) continue;

            BigInteger x = new BigInteger(key);
            JSONObject xyObj = root.getJSONObject(key);
            int base = Integer.parseInt(xyObj.getString("base"));
            BigInteger y = new BigInteger(xyObj.getString("value"), base);

            xList.add(x);
            yList.add(y);
        }

        BigInteger[][] A = new BigInteger[k][k];
        BigInteger[] Y = new BigInteger[k];

        for (int i = 0; i < k; i++) {
            BigInteger xi = xList.get(i);
            BigInteger power = BigInteger.ONE;
            for (int j = 0; j < k; j++) {
                A[i][j] = power;
                power = power.multiply(xi);
            }
            Y[i] = yList.get(i);
        }

        BigInteger[] coeffs = solveGaussian(A, Y);
        return coeffs[0]; // return the secret (constant term)
    }

    private static BigInteger[] solveGaussian(BigInteger[][] A, BigInteger[] Y) {
        int n = Y.length;

        for (int i = 0; i < n; i++) {
            int max = i;
            for (int j = i + 1; j < n; j++) {
                if (A[j][i].abs().compareTo(A[max][i].abs()) > 0) {
                    max = j;
                }
            }

            BigInteger[] tempRow = A[i];
            A[i] = A[max];
            A[max] = tempRow;

            BigInteger tempY = Y[i];
            Y[i] = Y[max];
            Y[max] = tempY;

            for (int j = i + 1; j < n; j++) {
                if (A[i][i].equals(BigInteger.ZERO)) continue;
                BigInteger factor = A[j][i].divide(A[i][i]);
                for (int k = i; k < n; k++) {
                    A[j][k] = A[j][k].subtract(factor.multiply(A[i][k]));
                }
                Y[j] = Y[j].subtract(factor.multiply(Y[i]));
            }
        }

        BigInteger[] x = new BigInteger[n];
        for (int i = n - 1; i >= 0; i--) {
            BigInteger sum = Y[i];
            for (int j = i + 1; j < n; j++) {
                sum = sum.subtract(A[i][j].multiply(x[j]));
            }
            x[i] = A[i][i].equals(BigInteger.ZERO) ? BigInteger.ZERO : sum.divide(A[i][i]);
        }

        return x;
    }
}
