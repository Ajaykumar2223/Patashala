package com.example.Patashala.controller;

import com.example.Patashala.model.Attempt;
import com.example.Patashala.model.Question;
import com.example.Patashala.model.Quiz;
import com.example.Patashala.repository.AttemptRepository;
import com.example.Patashala.repository.CourseRepository;
import com.example.Patashala.repository.QuestionRepository;
import com.example.Patashala.repository.QuizRepository;
import com.example.Patashala.util.RoleChecker;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/quizzes")
public class QuizController {

    private final QuizRepository quizRepo;
    private final QuestionRepository questionRepo;
    private final AttemptRepository attemptRepo;
    private final CourseRepository courseRepo;

    public QuizController(QuizRepository quizRepo, QuestionRepository questionRepo,
                         AttemptRepository attemptRepo, CourseRepository courseRepo) {
        this.quizRepo = quizRepo;
        this.questionRepo = questionRepo;
        this.attemptRepo = attemptRepo;
        this.courseRepo = courseRepo;
    }

    @GetMapping
    public String list(Model model, HttpSession session) {
        model.addAttribute("quizzes", quizRepo.findAll());
        model.addAttribute("isAdmin", RoleChecker.isAdmin(session));
        return "quiz/list";
    }

    @GetMapping("/view/{id}")
    public String view(@PathVariable int id, Model model, HttpSession session) {
        Quiz quiz = quizRepo.findById(id);
        if (quiz == null) {
            return "redirect:/quizzes";
        }
        List<Question> questions = questionRepo.findByQuizId(id);
        model.addAttribute("quiz", quiz);
        model.addAttribute("questions", questions);
        model.addAttribute("course", courseRepo.findById(quiz.getCourseId()));
        model.addAttribute("isAdmin", RoleChecker.isAdmin(session));
        return "quiz/view";
    }

    @GetMapping("/create")
    public String createForm(@RequestParam int courseId, Model model, HttpSession session) {
        if (!RoleChecker.isAdmin(session)) {
            model.addAttribute("error", "Only administrators can create quizzes");
            return "error";
        }
        model.addAttribute("courseId", courseId);
        model.addAttribute("course", courseRepo.findById(courseId));
        model.addAttribute("quiz", new Quiz());
        return "quiz/create";
    }

    @PostMapping("/create")
    public String create(@ModelAttribute Quiz quiz,
                        @RequestParam int courseId,
                        @RequestParam("questionTexts") String[] questionTexts,
                        @RequestParam("options") String[] options,
                        @RequestParam("correctAnswers") String[] correctAnswers,
                        @RequestParam(value = "points", required = false, defaultValue = "1") String[] points,
                        HttpSession session,
                        Model model) {
        if (!RoleChecker.isAdmin(session)) {
            model.addAttribute("error", "Only administrators can create quizzes");
            return "error";
        }
        quiz.setCourseId(courseId);
        Object uid = session.getAttribute("userId");
        if (uid instanceof Integer) {
            quiz.setCreatedBy((Integer) uid);
        }
        quizRepo.create(quiz);

        // Get the created quiz ID (simple approach: find by course and title)
        List<Quiz> quizzes = quizRepo.findByCourseId(courseId);
        Quiz createdQuiz = quizzes.stream()
                .filter(q -> q.getTitle().equals(quiz.getTitle()))
                .findFirst()
                .orElse(null);

        if (createdQuiz != null) {
            // Create questions
            for (int i = 0; i < questionTexts.length; i++) {
                if (questionTexts[i] != null && !questionTexts[i].trim().isEmpty()) {
                    Question question = new Question();
                    question.setQuizId(createdQuiz.getId());
                    question.setQuestionText(questionTexts[i]);
                    question.setOptions(options[i] != null ? options[i] : "");
                    question.setCorrectAnswer(correctAnswers[i] != null ? correctAnswers[i] : "");
                    // Get points from request, default to 1
                    try {
                        int questionPoints = (i < points.length && points[i] != null && !points[i].isEmpty()) 
                            ? Integer.parseInt(points[i]) : 1;
                        question.setPoints(questionPoints);
                    } catch (Exception e) {
                        question.setPoints(1);
                    }
                    questionRepo.create(question);
                }
            }
        }

        return "redirect:/courses/view/" + courseId;
    }

    @GetMapping("/take/{id}")
    public String takeQuiz(@PathVariable int id, Model model, HttpSession session) {
        Quiz quiz = quizRepo.findById(id);
        if (quiz == null) {
            return "redirect:/";
        }

        List<Question> questions = questionRepo.findByQuizId(id);
        model.addAttribute("quiz", quiz);
        model.addAttribute("questions", questions);
        model.addAttribute("course", courseRepo.findById(quiz.getCourseId()));
        return "quiz/take";
    }

    @PostMapping("/submit/{id}")
    public String submitQuiz(@PathVariable int id,
                            @RequestParam("answers") String[] answers,
                            HttpSession session,
                            Model model) {
        Quiz quiz = quizRepo.findById(id);
        if (quiz == null) {
            return "redirect:/";
        }

        List<Question> questions = questionRepo.findByQuizId(id);
        int score = 0;
        int totalPoints = 0;
        List<String> userAnswers = new ArrayList<>();
        List<String> correctAnswers = new ArrayList<>();

        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            totalPoints += q.getPoints();
            String userAnswer = (i < answers.length) ? answers[i] : "";
            userAnswers.add(userAnswer);
            correctAnswers.add(q.getCorrectAnswer());

            if (q.getCorrectAnswer() != null && q.getCorrectAnswer().equalsIgnoreCase(userAnswer.trim())) {
                score += q.getPoints();
            }
        }

        // Save attempt
        Object uid = session.getAttribute("userId");
        if (uid instanceof Integer) {
            Attempt attempt = new Attempt();
            attempt.setQuizId(id);
            attempt.setUserId((Integer) uid);
            attempt.setAnswers(String.join("|", userAnswers)); // Simple pipe-delimited format
            attempt.setScore(score);
            attemptRepo.create(attempt);
        }

        model.addAttribute("quiz", quiz);
        model.addAttribute("questions", questions);
        model.addAttribute("userAnswers", userAnswers);
        model.addAttribute("correctAnswers", correctAnswers);
        model.addAttribute("score", score);
        model.addAttribute("totalPoints", totalPoints);
        model.addAttribute("course", courseRepo.findById(quiz.getCourseId()));

        return "quiz/result";
    }

    @GetMapping("/result/{attemptId}")
    public String viewResult(@PathVariable int attemptId, Model model) {
        Attempt attempt = attemptRepo.findById(attemptId);
        if (attempt == null) {
            return "redirect:/";
        }

        Quiz quiz = quizRepo.findById(attempt.getQuizId());
        List<Question> questions = questionRepo.findByQuizId(quiz.getId());
        List<String> userAnswers = Arrays.asList(attempt.getAnswers().split("\\|"));

        model.addAttribute("quiz", quiz);
        model.addAttribute("questions", questions);
        model.addAttribute("userAnswers", userAnswers);
        model.addAttribute("score", attempt.getScore());
        model.addAttribute("course", courseRepo.findById(quiz.getCourseId()));

        return "quiz/result";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable int id, Model model, HttpSession session) {
        if (!RoleChecker.isAdmin(session)) {
            model.addAttribute("error", "Only administrators can edit quizzes");
            return "error";
        }
        Quiz quiz = quizRepo.findById(id);
        if (quiz == null) {
            return "redirect:/quizzes";
        }
        List<Question> questions = questionRepo.findByQuizId(id);
        model.addAttribute("quiz", quiz);
        model.addAttribute("questions", questions);
        model.addAttribute("course", courseRepo.findById(quiz.getCourseId()));
        return "quiz/edit";
    }

    @PostMapping("/edit/{id}")
    public String update(@PathVariable int id,
                        @ModelAttribute Quiz quiz,
                        @RequestParam("questionIds") String[] questionIds,
                        @RequestParam("questionTexts") String[] questionTexts,
                        @RequestParam("options") String[] options,
                        @RequestParam("correctAnswers") String[] correctAnswers,
                        @RequestParam("points") String[] points,
                        HttpSession session,
                        Model model) {
        if (!RoleChecker.isAdmin(session)) {
            model.addAttribute("error", "Only administrators can edit quizzes");
            return "error";
        }
        quiz.setId(id);
        quizRepo.update(quiz);

        // Update existing questions and create new ones
        for (int i = 0; i < questionTexts.length; i++) {
            if (questionTexts[i] != null && !questionTexts[i].trim().isEmpty()) {
                String questionIdStr = (i < questionIds.length) ? questionIds[i] : "";
                if (questionIdStr != null && !questionIdStr.trim().isEmpty() && !questionIdStr.equals("new")) {
                    // Update existing question
                    try {
                        int questionId = Integer.parseInt(questionIdStr);
                        Question question = questionRepo.findById(questionId);
                        if (question != null) {
                            question.setQuestionText(questionTexts[i]);
                            question.setOptions(options[i] != null ? options[i] : "");
                            question.setCorrectAnswer(correctAnswers[i] != null ? correctAnswers[i] : "");
                            question.setPoints(points[i] != null && !points[i].isEmpty() ? Integer.parseInt(points[i]) : 1);
                            questionRepo.update(question);
                        }
                    } catch (NumberFormatException e) {
                        // Invalid ID, create new question
                        Question newQuestion = new Question();
                        newQuestion.setQuizId(id);
                        newQuestion.setQuestionText(questionTexts[i]);
                        newQuestion.setOptions(options[i] != null ? options[i] : "");
                        newQuestion.setCorrectAnswer(correctAnswers[i] != null ? correctAnswers[i] : "");
                        newQuestion.setPoints(points[i] != null && !points[i].isEmpty() ? Integer.parseInt(points[i]) : 1);
                        questionRepo.create(newQuestion);
                    }
                } else {
                    // Create new question
                    Question newQuestion = new Question();
                    newQuestion.setQuizId(id);
                    newQuestion.setQuestionText(questionTexts[i]);
                    newQuestion.setOptions(options[i] != null ? options[i] : "");
                    newQuestion.setCorrectAnswer(correctAnswers[i] != null ? correctAnswers[i] : "");
                    newQuestion.setPoints(points[i] != null && !points[i].isEmpty() ? Integer.parseInt(points[i]) : 1);
                    questionRepo.create(newQuestion);
                }
            }
        }

        return "redirect:/quizzes/view/" + id;
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable int id, HttpSession session, Model model) {
        if (!RoleChecker.isAdmin(session)) {
            model.addAttribute("error", "Only administrators can delete quizzes");
            return "error";
        }
        Quiz quiz = quizRepo.findById(id);
        if (quiz != null) {
            // Delete all questions first (cascade should handle this, but being explicit)
            questionRepo.deleteByQuizId(id);
            quizRepo.delete(id);
        }
        return "redirect:/quizzes";
    }
}

