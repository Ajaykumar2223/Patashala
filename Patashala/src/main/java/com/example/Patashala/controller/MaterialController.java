package com.example.Patashala.controller;

import com.example.Patashala.model.Material;
import com.example.Patashala.repository.CourseRepository;
import com.example.Patashala.repository.MaterialRepository;
import com.example.Patashala.util.RoleChecker;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpSession;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Controller
@RequestMapping("/materials")
public class MaterialController {

    private final MaterialRepository materialRepo;
    private final CourseRepository courseRepo;
    private final String uploadDir;

    public MaterialController(MaterialRepository materialRepo, CourseRepository courseRepo,
                              @Value("${file.upload-dir:uploads}") String uploadDir) {
        this.materialRepo = materialRepo;
        this.courseRepo = courseRepo;
        this.uploadDir = uploadDir;
    }

    @GetMapping("/upload")
    public String uploadForm(@RequestParam int courseId, Model model, HttpSession session) {
        if (!RoleChecker.isAdmin(session)) {
            model.addAttribute("error", "Only administrators can upload materials");
            return "error";
        }
        model.addAttribute("courseId", courseId);
        model.addAttribute("course", courseRepo.findById(courseId));
        return "materials/upload";
    }

    @PostMapping("/upload")
    public String upload(@RequestParam("file") MultipartFile file,
                        @RequestParam int courseId,
                        HttpSession session,
                        Model model) {
        if (!RoleChecker.isAdmin(session)) {
            model.addAttribute("error", "Only administrators can upload materials");
            return "error";
        }
        if (file.isEmpty()) {
            model.addAttribute("error", "Please select a file");
            model.addAttribute("courseId", courseId);
            return "materials/upload";
        }

        try {
            // Create upload directory if it doesn't exist
            File uploadDirectory = new File(uploadDir);
            if (!uploadDirectory.exists()) {
                uploadDirectory.mkdirs();
            }

            // Generate unique filename to avoid conflicts
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".") 
                ? originalFilename.substring(originalFilename.lastIndexOf(".")) : "";
            String storedFilename = UUID.randomUUID().toString() + extension;
            Path filePath = Paths.get(uploadDir, storedFilename);

            // Save file
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            // Save metadata to DB
            Material material = new Material();
            material.setCourseId(courseId);
            material.setFilename(originalFilename);
            material.setStoredPath(filePath.toString());
            Object uid = session.getAttribute("userId");
            if (uid instanceof Integer) {
                material.setUploadedBy((Integer) uid);
            }
            materialRepo.create(material);

            return "redirect:/courses/view/" + courseId;
        } catch (IOException e) {
            model.addAttribute("error", "Failed to upload file: " + e.getMessage());
            model.addAttribute("courseId", courseId);
            return "materials/upload";
        }
    }

    @GetMapping("/download/{id}")
    @ResponseBody
    public ResponseEntity<Resource> download(@PathVariable int id) {
        Material material = materialRepo.findById(id);
        if (material == null) {
            return ResponseEntity.notFound().build();
        }

        File file = new File(material.getStoredPath());
        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new FileSystemResource(file);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + material.getFilename() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable int id, @RequestParam int courseId, HttpSession session, Model model) {
        if (!RoleChecker.isAdmin(session)) {
            model.addAttribute("error", "Only administrators can delete materials");
            return "error";
        }
        Material material = materialRepo.findById(id);
        if (material != null) {
            // Delete file from filesystem
            File file = new File(material.getStoredPath());
            if (file.exists()) {
                file.delete();
            }
            // Delete from DB
            materialRepo.delete(id);
        }
        return "redirect:/courses/view/" + courseId;
    }
}

