package com.example.bmi;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.NodeOrientation;           // << RTL-tuki
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.text.DateFormat;
import java.text.DecimalFormat;
import java.util.Date;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

public class BMIController {

    @FXML private Label lblWeight;
    @FXML private Label lblHeight;
    @FXML private Label lblResult;
    @FXML private Label lblClock;

    @FXML private TextField txtWeight;
    @FXML private TextField txtHeight;

    @FXML private Button btnCalculate;
    @FXML private Button btnEN, btnFR, btnUR, btnVI;

    private ResourceBundle rb;
    private Locale currentLocale = new Locale("en", "US");
    private final DecimalFormat df = new DecimalFormat("0.00");

    // DB
    private final BmiRepository repo = new BmiRepository();

    @FXML
    public void initialize() {
        setLanguage(currentLocale);
    }

    private void refreshTexts() {
        lblWeight.setText(rb.getString("lblWeight.text"));
        lblHeight.setText(rb.getString("lblHeight.text"));
        btnCalculate.setText(rb.getString("btnCalculate.text"));

        Date now = new Date();
        String timeStr = DateFormat.getDateTimeInstance(
                DateFormat.MEDIUM, DateFormat.MEDIUM, currentLocale
        ).format(now);
        lblClock.setText(rb.getString("lblClock.text") + " " + timeStr);
    }

    private void updateTitle() {
        Platform.runLater(() -> {
            if (lblResult != null && lblResult.getScene() != null) {
                Stage stage = (Stage) lblResult.getScene().getWindow();
                if (stage != null) {
                    stage.setTitle(rb.getString("app.title") + " — YOUR NAME HERE");
                }
            }
        });
    }

    private void loadBundle(Locale locale) {
        rb = ResourceBundle.getBundle("com.example.bmi.messages", locale);
    }

    // ---------- LISÄYS 1: RTL kielet ----------
    private static boolean isRtl(String lang) {
        return lang.equals("ar") || lang.equals("fa") || lang.equals("ur");
    }

    // ---------- LISÄYS 2: numerot ar/fa -> ASCII ----------
    private static String normalizeDigits(String s) {
        if (s == null || s.isEmpty()) return s;
        StringBuilder out = new StringBuilder(s.length());
        for (char ch : s.toCharArray()) {
            // Arabic-Indic ٠١٢٣٤٥٦٧٨٩
            if (ch >= '٠' && ch <= '٩') {
                out.append((char) ('0' + (ch - '٠')));
            }
            // Persian-Indic ۰۱۲۳۴۵۶۷۸۹
            else if (ch >= '۰' && ch <= '۹') {
                out.append((char) ('0' + (ch - '۰')));
            } else {
                out.append(ch);
            }
        }
        return out.toString();
    }

    private void setLanguage(Locale locale) {
        try {
            currentLocale = locale;
            loadBundle(locale);
            refreshTexts();
            updateTitle();

            // RTL-tuki juurielementille
            if (lblResult != null && lblResult.getScene() != null) {
                var root = lblResult.getScene().getRoot();
                root.setNodeOrientation(
                        isRtl(locale.getLanguage())
                                ? NodeOrientation.RIGHT_TO_LEFT
                                : NodeOrientation.LEFT_TO_RIGHT
                );
            }
        } catch (MissingResourceException e) {
            lblResult.setText("Missing language file: " + locale);
        }
    }

    @FXML
    public void onCalculateClick(ActionEvent e) {
        try {
            // Salli pilkku ja arabia/persia -numerot
            String wStr = normalizeDigits(txtWeight.getText().trim()).replace(',', '.');
            String hStr = normalizeDigits(txtHeight.getText().trim()).replace(',', '.');

            double weight = Double.parseDouble(wStr);     // kg
            double heightCm = Double.parseDouble(hStr);   // cm
            double heightM = heightCm / 100.0;

            if (weight <= 0 || heightM <= 0) throw new NumberFormatException();

            double bmi = weight / (heightM * heightM);
            lblResult.setText(rb.getString("lblResult.text") + " " + df.format(bmi));

            // Tallenna DB:hen (käytä standardia kielitagia)
            try {
                String localeCode = currentLocale.toLanguageTag(); // esim. en-US, ar, fa, ur, vi-VN
                repo.saveEntry(weight, heightCm, bmi, localeCode);
            } catch (Exception dbEx) {
                System.err.println("DB save failed: " + dbEx.getMessage());
            }

        } catch (NumberFormatException ex) {
            lblResult.setText(rb.getString("lblInvalid.text"));
        }
    }

    // kielet
    @FXML public void onENClick(ActionEvent e) { setLanguage(new Locale("en", "US")); }
    @FXML public void onFRClick(ActionEvent e) { setLanguage(new Locale("fr", "FR")); }
    @FXML public void onURClick(ActionEvent e) { setLanguage(new Locale("ur", "PK")); }
    @FXML public void onVIClick(ActionEvent e) { setLanguage(new Locale("vi", "VN")); }
    @FXML public void onARClick(ActionEvent e) { setLanguage(new Locale("ar")); }
    @FXML public void onFAClick(ActionEvent e) { setLanguage(new Locale("fa")); }
    @FXML public void onJAClick(ActionEvent e) { setLanguage(new Locale("ja","JP")); }
}

