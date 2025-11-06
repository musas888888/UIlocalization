package com.example.bmi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class BmiRepository {
    public void saveEntry(double weightKg, double heightCm, double bmiValue, String localeCode) {
        String sql = """
            INSERT INTO bmi_entries (weight_kg, height_cm, bmi_value, locale_code)
            VALUES (?, ?, ?, ?)
        """;
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDouble(1, weightKg);
            ps.setDouble(2, heightCm);
            ps.setDouble(3, bmiValue);
            ps.setString(4, localeCode);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace(); // halutessa näytä Alert
        }
    }
}

