package com.example.Patashala.controller;

import com.example.Patashala.repository.CourseRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {

    private final CourseRepository courseRepo;

    public HomeController(CourseRepository courseRepo) {
        this.courseRepo = courseRepo;
    }

    @GetMapping("/")
    public String index(Model model, HttpSession session) {
        model.addAttribute("courses", courseRepo.findAll());
        Object username = session.getAttribute("username");
        Object role = session.getAttribute("userRole");
        model.addAttribute("loggedIn", username != null);
        model.addAttribute("username", username);
        model.addAttribute("isAdmin", role != null && "ADMIN".equals(role.toString()));
        model.addAttribute("userRole", role);
        return "index";
    }
}

