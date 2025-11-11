package com.example.Patashala.repository;

import com.example.Patashala.model.Material;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class MaterialRepository {

    private final JdbcTemplate jdbc;

    public MaterialRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<Material> mapper = new RowMapper<Material>() {
        @Override
        public Material mapRow(ResultSet rs, int rowNum) throws SQLException {
            Material m = new Material();
            m.setId(rs.getInt("id"));
            m.setCourseId(rs.getInt("course_id"));
            m.setFilename(rs.getString("filename"));
            m.setStoredPath(rs.getString("stored_path"));
            m.setUploadedBy((Integer) rs.getObject("uploaded_by"));
            m.setUploadedAt(rs.getTimestamp("uploaded_at"));
            return m;
        }
    };

    public List<Material> findAll() {
        return jdbc.query("SELECT id, course_id, filename, stored_path, uploaded_by, uploaded_at FROM course_materials ORDER BY uploaded_at DESC", mapper);
    }

    public List<Material> findByCourseId(int courseId) {
        return jdbc.query("SELECT id, course_id, filename, stored_path, uploaded_by, uploaded_at FROM course_materials WHERE course_id = ? ORDER BY uploaded_at DESC",
                mapper, courseId);
    }

    public Material findById(int id) {
        List<Material> list = jdbc.query("SELECT id, course_id, filename, stored_path, uploaded_by, uploaded_at FROM course_materials WHERE id = ?",
                mapper, id);
        return list.isEmpty() ? null : list.get(0);
    }

    public int create(Material material) {
        return jdbc.update("INSERT INTO course_materials (course_id, filename, stored_path, uploaded_by) VALUES (?, ?, ?, ?)",
                material.getCourseId(), material.getFilename(), material.getStoredPath(), material.getUploadedBy());
    }

    public int delete(int id) {
        return jdbc.update("DELETE FROM course_materials WHERE id = ?", id);
    }
}

