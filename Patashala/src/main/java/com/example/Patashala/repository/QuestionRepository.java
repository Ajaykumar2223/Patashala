package com.example.Patashala.repository;

import com.example.Patashala.model.Question;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class QuestionRepository {

    private final JdbcTemplate jdbc;

    public QuestionRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<Question> mapper = new RowMapper<Question>() {
        @Override
        public Question mapRow(ResultSet rs, int rowNum) throws SQLException {
            Question q = new Question();
            q.setId(rs.getInt("id"));
            q.setQuizId(rs.getInt("quiz_id"));
            q.setQuestionText(rs.getString("question_text"));
            q.setOptions(rs.getString("options"));
            q.setCorrectAnswer(rs.getString("correct_answer"));
            q.setPoints(rs.getInt("points"));
            return q;
        }
    };

    public List<Question> findAll() {
        return jdbc.query("SELECT id, quiz_id, question_text, options, correct_answer, points FROM quiz_questions ORDER BY id", mapper);
    }

    public List<Question> findByQuizId(int quizId) {
        return jdbc.query("SELECT id, quiz_id, question_text, options, correct_answer, points FROM quiz_questions WHERE quiz_id = ? ORDER BY id",
                mapper, quizId);
    }

    public Question findById(int id) {
        List<Question> list = jdbc.query("SELECT id, quiz_id, question_text, options, correct_answer, points FROM quiz_questions WHERE id = ?",
                mapper, id);
        return list.isEmpty() ? null : list.get(0);
    }

    public int create(Question question) {
        return jdbc.update("INSERT INTO quiz_questions (quiz_id, question_text, options, correct_answer, points) VALUES (?, ?, ?, ?, ?)",
                question.getQuizId(), question.getQuestionText(), question.getOptions(), question.getCorrectAnswer(), question.getPoints());
    }

    public int update(Question question) {
        return jdbc.update("UPDATE quiz_questions SET question_text = ?, options = ?, correct_answer = ?, points = ? WHERE id = ?",
                question.getQuestionText(), question.getOptions(), question.getCorrectAnswer(), question.getPoints(), question.getId());
    }

    public int delete(int id) {
        return jdbc.update("DELETE FROM quiz_questions WHERE id = ?", id);
    }

    public int deleteByQuizId(int quizId) {
        return jdbc.update("DELETE FROM quiz_questions WHERE quiz_id = ?", quizId);
    }
}

