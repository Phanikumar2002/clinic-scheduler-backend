package com.example.repository;

import com.example.model.Appointment;
import com.example.model.AppointmentStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public class AppointmentRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final class AppointmentRowMapper implements RowMapper<Appointment> {
        @Override
        public Appointment mapRow(ResultSet rs, int rowNum) throws SQLException {
            Appointment a = new Appointment();
            a.setId(rs.getLong("id"));
            a.setUserId(rs.getLong("user_id"));
            a.setDoctorId(rs.getLong("doctor_id"));
            long resId = rs.getLong("resource_id");
            if (!rs.wasNull()) {
                a.setResourceId(resId);
            }
            a.setDate(rs.getDate("date").toLocalDate());
            a.setStartTime(rs.getTime("start_time").toLocalTime());
            a.setEndTime(rs.getTime("end_time").toLocalTime());
            a.setStatus(AppointmentStatus.valueOf(rs.getString("status")));
            a.setReason(rs.getString("reason"));
            a.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
            return a;
        }
    }

    public Long save(Appointment a) {
        String sql = "INSERT INTO appointments " +
                "(user_id, doctor_id, resource_id, date, start_time, end_time, status, reason) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        Long resourceId = a.getResourceId();
        Object resourceParam = (resourceId == null ? null : resourceId);

        jdbcTemplate.update(sql,
                a.getUserId(),
                a.getDoctorId(),
                resourceParam,
                Date.valueOf(a.getDate()),
                Time.valueOf(a.getStartTime()),
                Time.valueOf(a.getEndTime()),
                a.getStatus().name(),
                a.getReason());
        return jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
    }

    public List<Appointment> findByUser(Long userId) {
        String sql = "SELECT * FROM appointments WHERE user_id = ? ORDER BY date, start_time";
        return jdbcTemplate.query(sql, new AppointmentRowMapper(), userId);
    }

    /** All appointments for admin view. */
    public List<Appointment> findAll() {
        String sql = "SELECT * FROM appointments ORDER BY date, start_time";
        return jdbcTemplate.query(sql, new AppointmentRowMapper());
    }

    public void updateStatus(Long id, AppointmentStatus status) {
        String sql = "UPDATE appointments SET status = ? WHERE id = ?";
        jdbcTemplate.update(sql, status.name(), id);
    }

    // ===== Overlap helpers for conflict checks =====

    public boolean hasOverlapForDoctor(Long doctorId,
                                       LocalDate date,
                                       LocalTime from,
                                       LocalTime to) {
        String sql = "SELECT COUNT(*) FROM appointments " +
                "WHERE doctor_id = ? " +
                "AND date = ? " +
                "AND status <> 'CANCELLED' " +
                "AND NOT (end_time <= ? OR start_time >= ?)";

        Integer count = jdbcTemplate.queryForObject(sql, Integer.class,
                doctorId,
                Date.valueOf(date),
                Time.valueOf(from),
                Time.valueOf(to));
        return count != null && count > 0;
    }

    public boolean hasOverlapForUser(Long userId,
                                     LocalDate date,
                                     LocalTime from,
                                     LocalTime to) {
        String sql = "SELECT COUNT(*) FROM appointments " +
                "WHERE user_id = ? " +
                "AND date = ? " +
                "AND status <> 'CANCELLED' " +
                "AND NOT (end_time <= ? OR start_time >= ?)";

        Integer count = jdbcTemplate.queryForObject(sql, Integer.class,
                userId,
                Date.valueOf(date),
                Time.valueOf(from),
                Time.valueOf(to));
        return count != null && count > 0;
    }

    public boolean hasOverlapForResource(Long resourceId,
                                         LocalDate date,
                                         LocalTime from,
                                         LocalTime to) {
        String sql = "SELECT COUNT(*) FROM appointments " +
                "WHERE resource_id = ? " +
                "AND date = ? " +
                "AND status <> 'CANCELLED' " +
                "AND NOT (end_time <= ? OR start_time >= ?)";

        Integer count = jdbcTemplate.queryForObject(sql, Integer.class,
                resourceId,
                Date.valueOf(date),
                Time.valueOf(from),
                Time.valueOf(to));
        return count != null && count > 0;
    }
}
