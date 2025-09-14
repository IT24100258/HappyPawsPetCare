package DAO;

import Model.AppointmentManagement.Owner;
import Servlet.DB;

import java.sql.*;
import java.util.*;

public class OwnerDAO {

    private static Owner map(ResultSet rs) throws SQLException {
        Owner o = new Owner();
        o.setOwnerId(rs.getInt("ownerId"));
        o.setFullName(rs.getString("fullName"));
        o.setEmail(rs.getString("email"));
        o.setPhone(rs.getString("phone"));
        o.setPasswordHash(rs.getString("passwordHash"));
        Timestamp ts = rs.getTimestamp("createdAt");
        o.setCreatedAt(ts != null ? ts.toLocalDateTime() : null);
        return o;
    }

    public static List<Owner> getAll() throws Exception {
        final String SQL = "SELECT ownerId, fullName, email, phone, passwordHash, createdAt FROM owners";
        List<Owner> owners = new ArrayList<>();
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) owners.add(map(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Servlet.DB error while fetching owners.", e);
        }
        return owners;
    }

    public static Owner findByEmail(String email) throws Exception {
        final String SQL = "SELECT ownerId, fullName, email, phone, passwordHash, createdAt FROM owners WHERE email = ?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public static boolean emailExists(String email) throws Exception {
        final String SQL = "SELECT 1 FROM owners WHERE email = ?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public static void insert(Owner user) {
        final String SQL = "INSERT INTO dbo.owners (fullName, email, phone, passwordHash) " +
                "OUTPUT INSERTED.ownerId, INSERTED.createdAt VALUES (?,?,?,?)";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPhone());
            ps.setString(4, user.getPasswordHash());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    user.setOwnerId(rs.getInt("ownerId"));
                    Timestamp ts = rs.getTimestamp("createdAt");
                    user.setCreatedAt(ts != null ? ts.toLocalDateTime() : null);
                } else {
                    throw new SQLException("Insert failed: OUTPUT INSERTED returned no row.");
                }
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 2627 || e.getErrorCode() == 2601) {
                throw new RuntimeException("Email already exists.", e);
            }
            throw new RuntimeException("Servlet.DB error while inserting owner.", e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
