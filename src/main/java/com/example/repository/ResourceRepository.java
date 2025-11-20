package com.example.repository;

import com.example.model.Resource;
import com.example.model.ResourceType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
public class ResourceRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final class ResourceRowMapper implements RowMapper<Resource> {
        @Override
        public Resource mapRow(ResultSet rs, int rowNum) throws SQLException {
            Resource r = new Resource();
            r.setId(rs.getLong("id"));
            r.setName(rs.getString("name"));
            r.setType(ResourceType.valueOf(rs.getString("type")));
            r.setActive(rs.getBoolean("active"));
            return r;
        }
    }

    public List<Resource> findAllActive() {
        String sql = "SELECT * FROM resources WHERE active = 1 ORDER BY name";
        return jdbcTemplate.query(sql, new ResourceRowMapper());
    }

    public Optional<Resource> findById(Long id) {
        String sql = "SELECT * FROM resources WHERE id = ?";
        List<Resource> list = jdbcTemplate.query(sql, new ResourceRowMapper(), id);
        return list.stream().findFirst();
    }

    public Long save(Resource r) {
        String sql = "INSERT INTO resources (name, type, active) VALUES (?, ?, ?)";
        jdbcTemplate.update(sql,
                r.getName(),
                r.getType().name(),
                r.isActive());
        return jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
    }

    public void update(Resource r) {
        String sql = "UPDATE resources SET name = ?, type = ?, active = ? WHERE id = ?";
        jdbcTemplate.update(sql,
                r.getName(),
                r.getType().name(),
                r.isActive(),
                r.getId());
    }
}
