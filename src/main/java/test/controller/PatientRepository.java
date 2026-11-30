package test.controller;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

final class PatientRepository {
    private static final Properties CONFIG = loadConfig();

    PatientRepository() { }

    private static Properties loadConfig() {
        Properties properties = new Properties();
        try (InputStream in = PatientRepository.class.getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (in != null) properties.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de lire application.properties", e);
        }
        return properties;
    }

    private static Connection connect() throws SQLException {
        String driver = CONFIG.getProperty("db.driver", "").trim();
        try {
            if (!driver.isEmpty()) Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Pilote JDBC absent : " + driver + " (ajoutez-le dans WEB-INF/lib)", e);
        }
        return DriverManager.getConnection(CONFIG.getProperty("db.url"),
                CONFIG.getProperty("db.user", ""), CONFIG.getProperty("db.password", ""));
    }

    Patient authenticate(String email, String password) throws SQLException {
        String sql = "SELECT id, nom, prenom, email, date_naissance, mot_de_passe, role "
                + "FROM patient WHERE email = ?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || !PasswordUtil.verify(password, rs.getString("mot_de_passe"))) return null;
                Patient p = readPatient(rs);
                p.setId(rs.getLong("id"));
                p.setRole(rs.getString("role"));
                return p;
            }
        }
    }

    List<Patient> findAll() throws SQLException {
        List<Patient> patients = new ArrayList<>();
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(
                "SELECT id, nom, prenom, email, date_naissance, role FROM patient ORDER BY nom, prenom");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Patient p = readPatient(rs);
                p.setId(rs.getLong("id"));
                p.setRole(rs.getString("role"));
                patients.add(p);
            }
        }
        return patients;
    }

    Patient findById(long id) throws SQLException {
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(
                "SELECT id, nom, prenom, email, date_naissance, role FROM patient WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Patient p = readPatient(rs);
                p.setId(rs.getLong("id"));
                return p;
            }
        }
    }

    Patient findByEmail(String email) throws SQLException {
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(
                "SELECT id, nom, prenom, email, date_naissance, role FROM patient WHERE email = ?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Patient p = readPatient(rs);
                p.setId(rs.getLong("id"));
                return p;
            }
        }
    }

    long create(String nom, String prenom, String email, String password, String date, String role)
            throws SQLException {
        String sql = "INSERT INTO patient (nom, prenom, email, mot_de_passe, date_naissance, role) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nom.trim()); ps.setString(2, prenom.trim());
            ps.setString(3, email.trim().toLowerCase()); ps.setString(4, PasswordUtil.hash(password));
            ps.setString(5, date); ps.setString(6, role);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("La base n'a pas retourné l'identifiant créé.");
                return keys.getLong(1);
            }
        }
    }

    void update(long id, String nom, String prenom, String email, String password, String date, String role)
            throws SQLException {
        String sql = password == null || password.isEmpty()
                ? "UPDATE patient SET nom=?, prenom=?, email=?, date_naissance=?, role=? WHERE id=?"
                : "UPDATE patient SET nom=?, prenom=?, email=?, mot_de_passe=?, date_naissance=?, role=? WHERE id=?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nom.trim()); ps.setString(2, prenom.trim());
            ps.setString(3, email.trim().toLowerCase());
            int i = 4;
            if (password != null && !password.isEmpty()) ps.setString(i++, PasswordUtil.hash(password));
            ps.setString(i++, date); ps.setString(i++, role); ps.setLong(i, id);
            ps.executeUpdate();
        }
    }

    void delete(long id) throws SQLException {
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement("DELETE FROM patient WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    private Patient readPatient(ResultSet rs) throws SQLException {
        Patient p = new Patient();
        p.setNom(rs.getString("nom")); p.setPrenom(rs.getString("prenom"));
        p.setEmail(rs.getString("email")); p.setDateNaissance(rs.getString("date_naissance"));
        try { p.setRole(rs.getString("role")); } catch (SQLException ignored) { }
        return p;
    }
}
