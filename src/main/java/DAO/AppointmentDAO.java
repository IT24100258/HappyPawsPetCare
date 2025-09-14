package DAO;

import Model.AppointmentManagement.Appointment;
import Servlet.DB;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDAO {

    private static Appointment mapRow(ResultSet rs) throws SQLException {
        Appointment a = new Appointment();
        a.setAppointmentId(rs.getInt("appointment_id"));
        a.setPetUid(rs.getString("pet_uid"));
        a.setOwnerId(rs.getInt("owner_id"));
        int staff = rs.getInt("staff_id");
        a.setStaffId(rs.wasNull() ? null : staff);
        a.setType(rs.getString("type"));
        Timestamp ts = rs.getTimestamp("scheduled_at");
        a.setScheduledAt(ts != null ? ts.toLocalDateTime() : null);
        a.setStatus(rs.getString("status"));
        Timestamp cts = rs.getTimestamp("created_at");
        a.setCreatedAt(cts != null ? cts.toLocalDateTime() : null);
        a.setPhoneNo(rs.getString("phoneNo"));
        return a;
    }

    public static void insert(Appointment appt) throws Exception {
        final String SQL = "INSERT INTO appointments (pet_uid, owner_id, staff_id, type, scheduled_at, status) VALUES (?,?,?,?,?,?)";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, appt.getPetUid());
            ps.setInt(2, appt.getOwnerId());
            if (appt.getStaffId() == null) ps.setNull(3, Types.INTEGER); else ps.setInt(3, appt.getStaffId());
            ps.setString(4, appt.getType());
            ps.setTimestamp(5, Timestamp.valueOf(appt.getScheduledAt()));
            ps.setString(6, appt.getStatus());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) appt.setAppointmentId(keys.getInt(1));
            }
            // Optionally read back created_at if needed:
            Appointment fresh = findById(appt.getAppointmentId());
            if (fresh != null) appt.setCreatedAt(fresh.getCreatedAt());
        }
    }

    public static Appointment findById(int id) throws SQLException {
        final String SQL = "SELECT * FROM appointments WHERE appointment_id=?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static List<Appointment> findByPetUid(String petUid) throws Exception {
        final String SQL = "SELECT * FROM appointments WHERE pet_uid = ? ORDER BY scheduled_at DESC";
        List<Appointment> list = new ArrayList<>();
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL)) {
            ps.setString(1, petUid);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public static List<Appointment> getAll() throws Exception {
        final String SQL = "SELECT * FROM appointments ORDER BY scheduled_at DESC";
        List<Appointment> list = new ArrayList<>();
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    // Flexible search for dashboard filters
    public static List<Appointment> search(String petUid, String type, String status) throws Exception {
        StringBuilder sql = new StringBuilder("SELECT * FROM appointments");
        List<Object> params = new ArrayList<>();
        List<String> where = new ArrayList<>();

        if (petUid != null && !petUid.isBlank()) { where.add("pet_uid = ?"); params.add(petUid); }
        if (type != null && !type.isBlank()) { where.add("type = ?"); params.add(type); }
        if (status != null && !status.isBlank()) { where.add("LOWER(status) = LOWER(?)"); params.add(status); }

        if (!where.isEmpty()) sql.append(" WHERE ").append(String.join(" AND ", where));
        sql.append(" ORDER BY scheduled_at DESC");

        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                List<Appointment> list = new ArrayList<>();
                while (rs.next()) list.add(mapRow(rs));
                return list;
            }
        }
    }


    public static List<Appointment> findByOwner(int ownerId, String type, String status) throws Exception {
        StringBuilder sql = new StringBuilder("SELECT * FROM appointments WHERE owner_id = ?");
        List<Object> params = new ArrayList<>();
        params.add(ownerId);

        if (type != null && !type.isBlank()) { sql.append(" AND type = ?"); params.add(type); }
        if (status != null && !status.isBlank()) { sql.append(" AND LOWER(status) = LOWER(?)"); params.add(status); }

        sql.append(" ORDER BY scheduled_at DESC");

        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                List<Appointment> list = new ArrayList<>();
                while (rs.next()) list.add(mapRow(rs));
                return list;
            }
        }
    }

    public static Appointment findByIdForOwner(int appointmentId, int ownerId) throws Exception {
        final String SQL = "SELECT * FROM appointments WHERE appointment_id=? AND owner_id=?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL)) {
            ps.setInt(1, appointmentId);
            ps.setInt(2, ownerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }


    public static void update(Appointment appt) throws SQLException {
        if (appt.getAppointmentId() == null) throw new SQLException("appointment_id required");

        Appointment current = findById(appt.getAppointmentId());
        if (current == null) throw new SQLException("Model.AppointmentManagement.Appointment not found");

        String type       = appt.getType() != null ? appt.getType() : current.getType();
        LocalDateTime when= appt.getScheduledAt() != null ? appt.getScheduledAt() : current.getScheduledAt();
        String status     = appt.getStatus() != null ? appt.getStatus() : current.getStatus();
        Integer staffId   = appt.getStaffId() != null ? appt.getStaffId() : current.getStaffId();

        final String SQL = "UPDATE appointments SET type=?, scheduled_at=?, status=?, staff_id=? WHERE appointment_id=?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL)) {
            ps.setString(1, type);
            ps.setTimestamp(2, when != null ? Timestamp.valueOf(when) : null);
            ps.setString(3, status);
            if (staffId == null) ps.setNull(4, Types.INTEGER); else ps.setInt(4, staffId);
            ps.setInt(5, appt.getAppointmentId());
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static void delete(int id) throws Exception {
        final String SQL = "DELETE FROM appointments WHERE appointment_id=?";
        try (Connection conn = DB.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
