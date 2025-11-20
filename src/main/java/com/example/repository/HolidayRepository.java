package com.example.repository;

import com.example.model.Holiday;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

@Repository
public class HolidayRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final class HolidayRowMapper implements RowMapper<Holiday> {
        @Override
        public Holiday mapRow(ResultSet rs, int rowNum) throws SQLException {
            Holiday h = new Holiday();
            h.setId(rs.getLong("id"));
            h.setDate(rs.getDate("date").toLocalDate());
            h.setDescription(rs.getString("description"));
            return h;
        }
    }

    public List<Holiday> findAll() {
        String sql = "SELECT * FROM holidays ORDER BY date";
        return jdbcTemplate.query(sql, new HolidayRowMapper());
    }

    public boolean existsByDate(LocalDate date) {
        String sql = "SELECT COUNT(*) FROM holidays WHERE date = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, Date.valueOf(date));
        return count != null && count > 0;
    }

    public Long save(Holiday holiday) {
        String sql = "INSERT INTO holidays (date, description) VALUES (?, ?)";
        jdbcTemplate.update(sql,
                Date.valueOf(holiday.getDate()),
                holiday.getDescription());
        return jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
    }

    public void deleteById(Long id) {
        jdbcTemplate.update("DELETE FROM holidays WHERE id = ?", id);
    }
}
