package com.example.Patashala.repository;

import com.example.Patashala.model.Quiz;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class QuizRepository {

    private final JdbcTemplate jdbc;

    public QuizRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<Quiz> mapper = new RowMapper<Quiz>() {
        @Override
        public Quiz mapRow(ResultSet rs, int rowNum) throws SQLException {
            Quiz q = new Quiz();
            q.setId(rs.getInt("id"));
            q.setCourseId(rs.getInt("course_id"));
            q.setTitle(rs.getString("title"));
            q.setCreatedBy((Integer) rs.getObject("created_by"));
            q.setCreatedAt(rs.getTimestamp("created_at"));
            return q;
        }
    };

    public List<Quiz> findAll() {
        return jdbc.query("SELECT id, course_id, title, created_by, created_at FROM quizzes ORDER BY created_at DESC", mapper);
    }

    public List<Quiz> findByCourseId(int courseId) {
        return jdbc.query("SELECT id, course_id, title, created_by, created_at FROM quizzes WHERE course_id = ? ORDER BY created_at DESC",
                mapper, courseId);
    }

    public Quiz findById(int id) {
        List<Quiz> list = jdbc.query("SELECT id, course_id, title, created_by, created_at FROM quizzes WHERE id = ?",
                mapper, id);
        return list.isEmpty() ? null : list.get(0);
    }

    public int create(Quiz quiz) {
        return jdbc.update("INSERT INTO quizzes (course_id, title, created_by) VALUES (?, ?, ?)",
                quiz.getCourseId(), quiz.getTitle(), quiz.getCreatedBy());
    }

    public int update(Quiz quiz) {
        return jdbc.update("UPDATE quizzes SET title = ?, course_id = ? WHERE id = ?",
                quiz.getTitle(), quiz.getCourseId(), quiz.getId());
    }

    public int delete(int id) {
        return jdbc.update("DELETE FROM quizzes WHERE id = ?", id);
    }
}

