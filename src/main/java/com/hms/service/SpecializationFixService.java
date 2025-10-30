package com.hms.service;

import javax.sql.DataSource;
import java.sql.*;
import java.util.HashSet;
import java.util.Set;

public class SpecializationFixService {
    private final DataSource dataSource;

    public SpecializationFixService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void fixSpecializationEnum() {
        Set<String> validSpecializations = new HashSet<>();
        for (com.hms.entity.Specialization s : com.hms.entity.Specialization.values()) {
            validSpecializations.add(s.name());
        }
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery("SELECT DISTINCT specialization FROM doctor");
            while (rs.next()) {
                String dbValue = rs.getString(1);
                if (!validSpecializations.contains(dbValue)) {
                    System.out.println("Invalid specialization found: '" + dbValue + "', updating to 'GENERAL_SURGERY'");
                    try (PreparedStatement ps = conn.prepareStatement("UPDATE doctor SET specialization = 'GENERAL_SURGERY' WHERE specialization = ?")) {
                        ps.setString(1, dbValue);
                        ps.executeUpdate();
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Could not update specialization: " + e.getMessage());
        }
    }
}
