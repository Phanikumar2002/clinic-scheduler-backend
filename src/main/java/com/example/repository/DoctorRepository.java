package com.example.repository;

import com.example.model.Doctor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public class DoctorRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final class DoctorRowMapper implements RowMapper<Doctor> {
        @Override
        public Doctor mapRow(ResultSet rs, int rowNum) throws SQLException {
            Doctor d = new Doctor();
            d.setId(rs.getLong("id"));
            d.setName(rs.getString("name"));
            d.setSpecialization(rs.getString("specialization"));
            d.setWorkStartTime(rs.getTime("work_start_time").toLocalTime());
            d.setWorkEndTime(rs.getTime("work_end_time").toLocalTime());
            d.setActive(rs.getBoolean("active"));
            return d;
        }
    }

    public List<Doctor> findAllActive() {
        String sql = "SELECT * FROM doctors WHERE active = 1 ORDER BY name";
        return jdbcTemplate.query(sql, new DoctorRowMapper());
    }

    public Optional<Doctor> findById(Long id) {
        String sql = "SELECT * FROM doctors WHERE id = ?";
        List<Doctor> list = jdbcTemplate.query(sql, new DoctorRowMapper(), id);
        return list.stream().findFirst();
    }

    public Long save(Doctor doctor) {
        String sql = "INSERT INTO doctors (name, specialization, work_start_time, work_end_time, active) " +
                     "VALUES (?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql,
                doctor.getName(),
                doctor.getSpecialization(),
                java.sql.Time.valueOf(doctor.getWorkStartTime()),
                java.sql.Time.valueOf(doctor.getWorkEndTime()),
                doctor.isActive());
        return jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
    }

    public void update(Doctor doctor) {
        String sql = "UPDATE doctors SET name = ?, specialization = ?, work_start_time = ?, work_end_time = ?, active = ? " +
                     "WHERE id = ?";
        jdbcTemplate.update(sql,
                doctor.getName(),
                doctor.getSpecialization(),
                java.sql.Time.valueOf(doctor.getWorkStartTime()),
                java.sql.Time.valueOf(doctor.getWorkEndTime()),
                doctor.isActive(),
                doctor.getId());
    }
}
