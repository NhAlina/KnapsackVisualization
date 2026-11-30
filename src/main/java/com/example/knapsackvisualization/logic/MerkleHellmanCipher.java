package com.example.knapsackvisualization.logic;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MerkleHellmanCipher {

    private static final int BITS = 8;
    private long[] privateKey;
    private long[] publicKey;
    private long q;
    private long r;

    public void generateKeys() {
        Random rnd = new Random();
        long[] w = new long[BITS];
        long sum = 0;
        w[0] = rnd.nextInt(10) + 1;
        sum = w[0];
        for (int i = 1; i < BITS; i++) {
            w[i] = sum + rnd.nextInt(10) + 1;
            sum += w[i];
        }
        long qVal = sum + rnd.nextInt(50) + 1;
        long rVal;
        int attempts = 0;
        do {
            rVal = 2 + rnd.nextInt((int) (qVal - 2));
            attempts++;
            if (attempts > 10_000)
                throw new IllegalStateException(
                        "Не вдалося знайти r за 10000 спроб. Спробуйте ще раз.");
        } while (gcd(rVal, qVal) != 1);

        this.privateKey = w;
        this.q = qVal;
        this.r = rVal;
        computePublicKey();
    }

    public void setPrivateKey(long[] privateKey, long q, long r) {
        validatePrivateKey(privateKey);
        long sum = 0;
        for (long w : privateKey) sum += w;
        if (q <= sum)
            throw new IllegalArgumentException(
                    "q має бути > суми елементів приватного ключа (" + sum + ").");
        if (gcd(r, q) != 1)
            throw new IllegalArgumentException(
                    "НСД(r=" + r + ", q=" + q + ") ≠ 1. Оберіть інший r.");
        this.privateKey = privateKey.clone();
        this.q = q;
        this.r = r;
        computePublicKey();
    }

    public void computePublicKey() {
        if (privateKey == null)
            throw new IllegalStateException("Приватний ключ не встановлено.");
        publicKey = new long[privateKey.length];
        for (int i = 0; i < privateKey.length; i++) {
            publicKey[i] = (r * privateKey[i]) % q;
        }
    }

    public long[] encrypt(String text) {
        if (publicKey == null)
            throw new IllegalStateException("Спочатку обчисліть публічний ключ.");
        if (text == null || text.isBlank())
            throw new IllegalArgumentException("Текст не може бути порожнім.");
        for (char ch : text.toCharArray()) {
            if (ch > 127)
                throw new IllegalArgumentException(
                        "Символ '" + ch + "' виходить за межі ASCII (0–127).");
        }

        long[] cipher = new long[text.length()];
        for (int idx = 0; idx < text.length(); idx++) {
            int ascii = text.charAt(idx);
            long c = 0;
            for (int i = 0; i < BITS; i++) {
                int bit = (ascii >> (BITS - 1 - i)) & 1;
                c += publicKey[i] * bit;
            }
            cipher[idx] = c;
        }
        return cipher;
    }

    // Дешифрування
    public String decrypt(long[] cipher) {
        if (privateKey == null)
            throw new IllegalStateException("Приватний ключ не встановлено.");
        if (cipher == null || cipher.length == 0)
            throw new IllegalArgumentException("Масив шифртексту порожній.");

        long rInv = modInverse(r, q);
        StringBuilder result = new StringBuilder();

        for (int idx = 0; idx < cipher.length; idx++) {
            long cPrime = (rInv * cipher[idx]) % q;

            // Жадібний розв'язок суперзростаючого рюкзака
            int[] bits = new int[BITS];
            long rem = cPrime;
            for (int i = BITS - 1; i >= 0; i--) {
                if (privateKey[i] <= rem) {
                    bits[i] = 1;
                    rem -= privateKey[i];
                }
            }
            if (rem != 0)
                throw new IllegalStateException(
                        "Помилка дешифрування числа #" + (idx + 1)
                                + ": залишок rem=" + rem + " ≠ 0. "
                                + "Перевірте ключі та шифртекст.");

            int ascii = 0;
            for (int i = 0; i < BITS; i++) {
                ascii |= bits[i] << (BITS - 1 - i);
            }
            result.append((char) ascii);
        }
        return result.toString();
    }

    public long[] getPrivateKey() {
        return privateKey == null ? null : privateKey.clone();
    }

    public long[] getPublicKey() {
        return publicKey == null ? null : publicKey.clone();
    }

    public long getQ() { return q; }

    public long getR() { return r; }

    public long getRInverse() { return modInverse(r, q); }

    public int getBits() { return BITS; }

    private long gcd(long a, long b) {
        return b == 0 ? a : gcd(b, a % b);
    }

    private long[] extendedGcd(long a, long b) {
        if (b == 0) return new long[]{a, 1, 0};
        long[] rec = extendedGcd(b, a % b);
        return new long[]{rec[0], rec[2], rec[1] - (a / b) * rec[2]};
    }

    private long modInverse(long rVal, long qVal) {
        long[] res = extendedGcd(rVal, qVal);
        return ((res[1] % qVal) + qVal) % qVal;
    }

    private void validatePrivateKey(long[] w) {
        if (w == null || w.length != BITS)
            throw new IllegalArgumentException(
                    "Приватний ключ повинен містити рівно " + BITS + " елементів.");
        long runningSum = 0;
        for (int i = 0; i < w.length; i++) {
            if (w[i] <= 0)
                throw new IllegalArgumentException(
                        "Всі елементи ключа мають бути > 0.");
            if (i > 0 && w[i] <= runningSum)
                throw new IllegalArgumentException(
                        "Послідовність не суперзростаюча: w[" + i + "]="
                                + w[i] + " ≤ sum попередніх=" + runningSum + ".");
            runningSum += w[i];
        }
    }
}