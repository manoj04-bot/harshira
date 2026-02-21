import java.math.BigInteger;
import java.util.*;
import java.io.*;
import com.google.gson.*;

public class Main {

    static class Point {
        BigInteger x;
        BigInteger y;

        Point(BigInteger x, BigInteger y) {
            this.x = x;
            this.y = y;
        }
    }

    public static void main(String[] args) throws Exception {

        // Read JSON file
        Reader reader = new FileReader("input.json");
        JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();

        // Read n and k
        JsonObject keys = json.getAsJsonObject("keys");
        int n = keys.get("n").getAsInt();
        int k = keys.get("k").getAsInt();

        List<Point> points = new ArrayList<>();

        // Read all points
        for (String key : json.keySet()) {

            if (key.equals("keys"))
                continue;

            JsonObject obj = json.getAsJsonObject(key);

            int base = obj.get("base").getAsInt();
            String value = obj.get("value").getAsString();

            BigInteger x = new BigInteger(key);
            BigInteger y = new BigInteger(value, base);

            points.add(new Point(x, y));
        }

        // Sort by x value
        points.sort(Comparator.comparing(p -> p.x));

        // Take first k points
        List<Point> selected = points.subList(0, k);

        BigInteger constant = lagrangeAtZero(selected);

        System.out.println("Constant term (C) = " + constant);
    }

    static BigInteger lagrangeAtZero(List<Point> points) {

        BigInteger result = BigInteger.ZERO;
        int k = points.size();

        for (int i = 0; i < k; i++) {

            BigInteger xi = points.get(i).x;
            BigInteger yi = points.get(i).y;

            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;

            for (int j = 0; j < k; j++) {
                if (i == j)
                    continue;

                BigInteger xj = points.get(j).x;

                numerator = numerator.multiply(xj.negate());
                denominator = denominator.multiply(xi.subtract(xj));
            }

            BigInteger term = yi.multiply(numerator).divide(denominator);
            result = result.add(term);
        }

        return result;
    }
}