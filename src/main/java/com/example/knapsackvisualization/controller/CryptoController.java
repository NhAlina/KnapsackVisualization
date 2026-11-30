package com.example.knapsackvisualization.controller;
import com.example.knapsackvisualization.logic.MerkleHellmanCipher;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class CryptoController {
    @FXML private TextField  privateKeyField;
    @FXML private TextField  qField;
    @FXML private TextField  rField;
    @FXML private TextArea   publicKeyArea;
    @FXML private TextArea   plaintextArea;
    @FXML private TextArea   ciphertextArea;
    @FXML private TextArea   decryptInputArea;
    @FXML private TextArea   decryptOutputArea;
    @FXML private Label      cryptoStatusLabel;

    private final MerkleHellmanCipher cipher = new MerkleHellmanCipher();

    @FXML
    public void initialize() {
        privateKeyField.setText("2,3,7,14,30,57,120,251");
        qField.setText("491");
        rField.setText("41");
    }

    @FXML
    private void onGenerateKeys() {
        clearStatus();
        try {
            cipher.generateKeys();
            fillFieldsFromCipher();
            showInfo("Ключі згенеровано! Натисніть «Обчислити публічний ключ».");
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void onComputePublicKey() {
        clearStatus();
        try {
            long[] w = parseCSV(privateKeyField.getText(), "Приватний ключ");
            long qVal = parseLong(qField.getText(), "q");
            long rVal = parseLong(rField.getText(), "r");

            cipher.setPrivateKey(w, qVal, rVal);

            long[] pub = cipher.getPublicKey();
            StringBuilder sb = new StringBuilder("β = [");
            for (int i = 0; i < pub.length; i++) {
                sb.append(pub[i]);
                if (i < pub.length - 1) sb.append(", ");
            }
            sb.append("]\n\nq = ").append(cipher.getQ())
                    .append(", r = ").append(cipher.getR())
                    .append(", r⁻¹ mod q = ").append(cipher.getRInverse());
            publicKeyArea.setText(sb.toString());

            showInfo("Публічний ключ обчислено. Тепер можна шифрувати!");
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void onEncrypt() {
        clearStatus();
        try {
            long[] result = cipher.encrypt(plaintextArea.getText());

            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < result.length; i++) {
                sb.append(result[i]);
                if (i < result.length - 1) sb.append(", ");
            }
            String out = sb.toString();
            ciphertextArea.setText(out);
            decryptInputArea.setText(out);  // автоматична копія

            showInfo("Зашифровано " + result.length + " символів.");
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void onDecrypt() {
        clearStatus();
        try {
            long[] cipherNums = parseCSV(decryptInputArea.getText(), "Шифртекст");
            String decrypted = cipher.decrypt(cipherNums);
            decryptOutputArea.setText(decrypted);
            showInfo("Розшифровано " + cipherNums.length
                    + " чисел → \"" + decrypted + "\"");
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void fillFieldsFromCipher() {
        long[] priv = cipher.getPrivateKey();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < priv.length; i++) {
            sb.append(priv[i]);
            if (i < priv.length - 1) sb.append(", ");
        }
        privateKeyField.setText(sb.toString());
        qField.setText(String.valueOf(cipher.getQ()));
        rField.setText(String.valueOf(cipher.getR()));
    }

    private long[] parseCSV(String input, String fieldName) {
        if (input == null || input.isBlank())
            throw new IllegalArgumentException(
                    fieldName + ": поле не може бути порожнім.");
        String[] parts = input.trim().split("[,\\s]+");
        long[] result = new long[parts.length];
        for (int i = 0; i < parts.length; i++) {
            try {
                result[i] = Long.parseLong(parts[i].trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        fieldName + ": «" + parts[i] + "» — не ціле число.");
            }
        }
        return result;
    }

    private long parseLong(String input, String fieldName) {
        try {
            return Long.parseLong(input.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    fieldName + " повинен бути цілим числом.");
        }
    }

    private void showError(String msg) {
        cryptoStatusLabel.setStyle("-fx-text-fill: #c62828; -fx-font-size: 11;");
        cryptoStatusLabel.setText("⚠ " + msg);
    }

    private void showInfo(String msg) {
        cryptoStatusLabel.setStyle("-fx-text-fill: #1b5e20; -fx-font-size: 11;");
        cryptoStatusLabel.setText("✓ " + msg);
    }

    private void clearStatus() {
        cryptoStatusLabel.setText("");
    }
}