package com.example.Patashala.repository;

import com.example.Patashala.model.Attempt;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class AttemptRepository {

    private final JdbcTemplate jdbc;

    public AttemptRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<Attempt> mapper = new RowMapper<Attempt>() {
        @Override
        public Attempt mapRow(ResultSet rs, int rowNum) throws SQLException {
            Attempt a = new Attempt();
            a.setId(rs.getInt("id"));
            a.setQuizId(rs.getInt("quiz_id"));
            a.setUserId(rs.getInt("user_id"));
            a.setAnswers(rs.getString("answers"));
            a.setScore((Integer) rs.getObject("score"));
            a.setAttemptedAt(rs.getTimestamp("attempted_at"));
            return a;
        }
    };

    public List<Attempt> findAll() {
        return jdbc.query("SELECT id, quiz_id, user_id, answers, score, attempted_at FROM quiz_attempts ORDER BY attempted_at DESC", mapper);
    }

    public List<Attempt> findByQuizId(int quizId) {
        return jdbc.query("SELECT id, quiz_id, user_id, answers, score, attempted_at FROM quiz_attempts WHERE quiz_id = ? ORDER BY attempted_at DESC",
                mapper, quizId);
    }

    public List<Attempt> findByUserId(int userId) {
        return jdbc.query("SELECT id, quiz_id, user_id, answers, score, attempted_at FROM quiz_attempts WHERE user_id = ? ORDER BY attempted_at DESC",
                mapper, userId);
    }

    public Attempt findById(int id) {
        List<Attempt> list = jdbc.query("SELECT id, quiz_id, user_id, answers, score, attempted_at FROM quiz_attempts WHERE id = ?",
                mapper, id);
        return list.isEmpty() ? null : list.get(0);
    }

    public int create(Attempt attempt) {
        return jdbc.update("INSERT INTO quiz_attempts (quiz_id, user_id, answers, score) VALUES (?, ?, ?, ?)",
                attempt.getQuizId(), attempt.getUserId(), attempt.getAnswers(), attempt.getScore());
    }

    public int delete(int id) {
        return jdbc.update("DELETE FROM quiz_attempts WHERE id = ?", id);
    }
}

