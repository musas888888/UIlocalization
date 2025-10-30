package com.example.bmi;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.application.Platform;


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

    private void setLanguage(Locale locale) {
        try {
            currentLocale = locale;
            loadBundle(locale);
            refreshTexts();
            updateTitle();
        } catch (MissingResourceException e) {
            lblResult.setText("Missing language file: " + locale);
        }
    }

    @FXML
    public void onCalculateClick(ActionEvent e) {
        try {
            double weight = Double.parseDouble(txtWeight.getText().trim());     // kg
            double heightCm = Double.parseDouble(txtHeight.getText().trim());   // cm
            double heightM = heightCm / 100.0;

            if (weight <= 0 || heightM <= 0) throw new NumberFormatException();

            double bmi = weight / (heightM * heightM);
            lblResult.setText(rb.getString("lblResult.text") + " " + df.format(bmi));
        } catch (NumberFormatException ex) {
            lblResult.setText(rb.getString("lblInvalid.text"));
        }
    }

    @FXML public void onENClick(ActionEvent e) { setLanguage(new Locale("en", "US")); }
    @FXML public void onFRClick(ActionEvent e) { setLanguage(new Locale("fr", "FR")); }
    @FXML public void onURClick(ActionEvent e) { setLanguage(new Locale("ur", "PA")); }
    @FXML public void onVIClick(ActionEvent e) { setLanguage(new Locale("vi", "VI")); }
}
