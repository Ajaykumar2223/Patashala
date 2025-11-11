package com.example.Patashala.repository;

import com.example.Patashala.model.Course;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class CourseRepository {

    private final JdbcTemplate jdbc;

    public CourseRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<Course> mapper = new RowMapper<Course>() {
        @Override
        public Course mapRow(ResultSet rs, int rowNum) throws SQLException {
            Course c = new Course();
            c.setId(rs.getInt("id"));
            c.setTitle(rs.getString("title"));
            c.setDescription(rs.getString("description"));
            c.setCreatedBy((Integer)rs.getObject("created_by"));
            return c;
        }
    };

    public List<Course> findAll() {
        return jdbc.query("SELECT id, title, description, created_by FROM courses ORDER BY id DESC", mapper);
    }

    public Course findById(int id) {
        return jdbc.queryForObject("SELECT id, title, description, created_by FROM courses WHERE id = ?", mapper, id);
    }

    public int create(Course course) {
        return jdbc.update("INSERT INTO courses (title, description, created_by) VALUES (?, ?, ?)",
                course.getTitle(), course.getDescription(), course.getCreatedBy());
    }

    public int delete(int id) {
        return jdbc.update("DELETE FROM courses WHERE id = ?", id);
    }
}
