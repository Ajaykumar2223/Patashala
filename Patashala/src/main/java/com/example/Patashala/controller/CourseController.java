package com.example.Patashala.controller;

import com.example.Patashala.model.Course;
import com.example.Patashala.repository.CourseRepository;
import com.example.Patashala.repository.MaterialRepository;
import com.example.Patashala.repository.QuizRepository;
import com.example.Patashala.util.RoleChecker;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/courses")
public class CourseController {

    private final CourseRepository courseRepo;
    private final MaterialRepository materialRepo;
    private final QuizRepository quizRepo;

    public CourseController(CourseRepository courseRepo, MaterialRepository materialRepo, QuizRepository quizRepo) {
        this.courseRepo = courseRepo;
        this.materialRepo = materialRepo;
        this.quizRepo = quizRepo;
    }

    @GetMapping
    public String list(Model model, HttpSession session) {
        model.addAttribute("courses", courseRepo.findAll());
        model.addAttribute("isAdmin", RoleChecker.isAdmin(session));
        return "courses/list";
    }

    @GetMapping("/create")
    public String form(Model model, HttpSession session) {
        if (!RoleChecker.isAdmin(session)) {
            model.addAttribute("error", "Only administrators can create courses");
            return "error";
        }
        model.addAttribute("course", new Course());
        return "courses/form";
    }

    @PostMapping("/create")
    public String create(@ModelAttribute Course course, HttpSession session, Model model) {
        if (!RoleChecker.isAdmin(session)) {
            model.addAttribute("error", "Only administrators can create courses");
            return "error";
        }
        Object uid = session.getAttribute("userId");
        if (uid instanceof Integer) {
            course.setCreatedBy((Integer) uid);
        }
        courseRepo.create(course);
        return "redirect:/courses";
    }

    @GetMapping("/view/{id}")
    public String view(@PathVariable int id, Model model, HttpSession session) {
        Course course = courseRepo.findById(id);
        if (course == null) {
            return "redirect:/courses";
        }
        Object username = session.getAttribute("username");
        Object role = session.getAttribute("userRole");
        model.addAttribute("course", course);
        model.addAttribute("materials", materialRepo.findByCourseId(id));
        model.addAttribute("quizzes", quizRepo.findByCourseId(id));
        model.addAttribute("loggedIn", username != null);
        model.addAttribute("isAdmin", RoleChecker.isAdmin(session));
        model.addAttribute("userRole", role);
        return "courses/view";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable int id, HttpSession session, Model model) {
        if (!RoleChecker.isAdmin(session)) {
            model.addAttribute("error", "Only administrators can delete courses");
            return "error";
        }
        courseRepo.delete(id);
        return "redirect:/courses";
    }
}
