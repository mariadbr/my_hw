package api.generators;

import org.apache.commons.lang3.RandomStringUtils;

import java.util.concurrent.ThreadLocalRandom;

public class RandomData {
    private RandomData() {}

    public static float getRandomPositiveFloat() {
        return ThreadLocalRandom.current().nextInt(1, 500001)
                / 100.0f; // от 0.01 до 5000.00, шаг: 0.01
    }

    public static float getRandomPositiveFloat(float minAmount, float maxAmount) {
        int minCents = Math.round(minAmount * 100);
        int maxCents = Math.round(maxAmount * 100);
        return ThreadLocalRandom.current().nextInt(minCents, maxCents + 1) / 100.0f;
    }

    public static float getRandomNegativeFloat() {
        return -getRandomPositiveFloat();
    }

    public static String getRandomValidName() {
        return RandomStringUtils.randomAlphabetic(1).toUpperCase()
                + RandomStringUtils.randomAlphabetic(3).toLowerCase()
                + " "
                + RandomStringUtils.randomAlphabetic(1).toUpperCase()
                + RandomStringUtils.randomAlphabetic(4).toLowerCase();
    }
}
