package com.example.Patashala.controller;

import com.example.Patashala.repository.CourseRepository;
import com.example.Patashala.repository.MaterialRepository;
import com.example.Patashala.repository.QuizRepository;
import com.example.Patashala.repository.UserRepository;
import com.example.Patashala.util.RoleChecker;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final CourseRepository courseRepo;
    private final MaterialRepository materialRepo;
    private final QuizRepository quizRepo;
    private final UserRepository userRepo;

    public AdminController(CourseRepository courseRepo, MaterialRepository materialRepo,
                          QuizRepository quizRepo, UserRepository userRepo) {
        this.courseRepo = courseRepo;
        this.materialRepo = materialRepo;
        this.quizRepo = quizRepo;
        this.userRepo = userRepo;
    }

    @GetMapping
    public String dashboard(Model model, HttpSession session) {
        if (!RoleChecker.isAdmin(session)) {
            model.addAttribute("error", "Access denied. Admin privileges required.");
            return "error";
        }

        model.addAttribute("courses", courseRepo.findAll());
        model.addAttribute("materials", materialRepo.findAll());
        model.addAttribute("quizzes", quizRepo.findAll());
        model.addAttribute("users", userRepo.findAll());
        model.addAttribute("totalCourses", courseRepo.findAll().size());
        model.addAttribute("totalMaterials", materialRepo.findAll().size());
        model.addAttribute("totalQuizzes", quizRepo.findAll().size());
        model.addAttribute("totalUsers", userRepo.findAll().size());

        return "admin/dashboard";
    }
}

