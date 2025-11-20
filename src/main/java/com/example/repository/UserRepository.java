package com.example.repository;

import com.example.model.Role;
import com.example.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
public class UserRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final class UserRowMapper implements RowMapper<User> {
        @Override
        public User mapRow(ResultSet rs, int rowNum) throws SQLException {
            User u = new User();
            u.setId(rs.getLong("id"));
            u.setName(rs.getString("name"));
            u.setPhone(rs.getString("phone"));
            u.setPasswordHash(rs.getString("password_hash"));
            u.setRole(Role.valueOf(rs.getString("role")));
            u.setActive(rs.getBoolean("active"));
            u.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
            return u;
        }
    }

    public Optional<User> findByPhone(String phone) {
        String sql = "SELECT * FROM users WHERE phone = ? AND active = 1";
        List<User> list = jdbcTemplate.query(sql, new UserRowMapper(), phone);
        return list.stream().findFirst();
    }

    public Optional<User> findById(Long id) {
        String sql = "SELECT * FROM users WHERE id = ? AND active = 1";
        List<User> list = jdbcTemplate.query(sql, new UserRowMapper(), id);
        return list.stream().findFirst();
    }

    public Long save(User user) {
        String sql = "INSERT INTO users (name, phone, password_hash, role, active) VALUES (?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql,
                user.getName(),
                user.getPhone(),
                user.getPasswordHash(),
                user.getRole().name(),
                user.isActive());
        // simplest: fetch last inserted id
        return jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
    }
}
