package com.example.Patashala.repository;

import com.example.Patashala.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class UserRepository {

    private final JdbcTemplate jdbc;

    public UserRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<User> mapper = new RowMapper<User>() {
        @Override
        public User mapRow(ResultSet rs, int rowNum) throws SQLException {
            User u = new User();
            u.setId(rs.getInt("id"));
            u.setUsername(rs.getString("username"));
            u.setPasswordHash(rs.getString("password_hash"));
            u.setFullName(rs.getString("full_name"));
            u.setRole(rs.getString("role"));
            return u;
        }
    };

    public List<User> findAll() {
        return jdbc.query("SELECT id, username, password_hash, full_name, role FROM users", mapper);
    }

    public User findById(int id) {
        return jdbc.queryForObject("SELECT id, username, password_hash, full_name, role FROM users WHERE id = ?", mapper, id);
    }

    public User findByUsername(String username) {
        List<User> list = jdbc.query("SELECT id, username, password_hash, full_name, role FROM users WHERE username = ?", mapper, username);
        return list.isEmpty() ? null : list.get(0);
    }

    public int create(User user) {
        return jdbc.update("INSERT INTO users (username, password_hash, full_name, role) VALUES (?, ?, ?, ?)",
                user.getUsername(), user.getPasswordHash(), user.getFullName(), user.getRole());
    }

    public int update(User user) {
        return jdbc.update("UPDATE users SET username = ?, password_hash = ?, full_name = ?, role = ? WHERE id = ?",
                user.getUsername(), user.getPasswordHash(), user.getFullName(), user.getRole(), user.getId());
    }

    public int delete(int id) {
        return jdbc.update("DELETE FROM users WHERE id = ?", id);
    }
}
