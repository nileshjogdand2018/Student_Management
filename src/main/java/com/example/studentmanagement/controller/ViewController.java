package com.example.studentmanagement.controller;

import com.example.studentmanagement.dto.StudentDto;
import com.example.studentmanagement.dto.UserDto;
import com.example.studentmanagement.service.StudentService;
import com.example.studentmanagement.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequiredArgsConstructor
public class ViewController {

    private final StudentService studentService;
    private final UserService userService;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("totalStudents", studentService.getTotalStudents());
        model.addAttribute("activeStudents", studentService.getActiveStudents());
        model.addAttribute("inactiveStudents", studentService.getInactiveStudents());
        model.addAttribute("totalCourses", studentService.getCoursesCount());
        model.addAttribute("recentStudents", studentService.getRecentStudents());
        return "dashboard";
    }

    @GetMapping("/students")
    public String students(@RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "10") int size,
                           @RequestParam(required = false) String name,
                           @RequestParam(required = false) String email,
                           @RequestParam(required = false) String course,
                           @RequestParam(required = false) String status,
                           @RequestParam(required = false) String city,
                           @RequestParam(defaultValue = "createdDate") String sort,
                           @RequestParam(defaultValue = "desc") String direction,
                           Model model) {
        Sort sortOrder = direction.equalsIgnoreCase("asc") ? Sort.by(sort).ascending() : Sort.by(sort).descending();
        Pageable pageable = PageRequest.of(page, size, sortOrder);
        Page<StudentDto> studentPage = studentService.searchStudents(name, email, course, status, city, pageable);
        model.addAttribute("studentPage", studentPage);
        model.addAttribute("students", studentPage.getContent());
        model.addAttribute("name", name);
        model.addAttribute("email", email);
        model.addAttribute("course", course);
        model.addAttribute("status", status);
        model.addAttribute("city", city);
        return "students";
    }

    @GetMapping("/students/add")
    @PreAuthorize("hasRole('ADMIN')")
    public String showAddStudentForm(Model model) {
        model.addAttribute("student", new StudentDto());
        return "student-add";
    }

    @PostMapping("/students/add")
    @PreAuthorize("hasRole('ADMIN')")
    public String createStudent(@Valid @ModelAttribute("student") StudentDto studentDto,
                                BindingResult bindingResult,
                                @RequestParam(value = "studentPhoto", required = false) MultipartFile file,
                                Model model) {
        if (bindingResult.hasErrors()) {
            return "student-add";
        }
        studentService.createStudent(studentDto, file);
        return "redirect:/students";
    }

    @GetMapping("/students/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String showEditStudentForm(@PathVariable Long id, Model model) {
        model.addAttribute("student", studentService.getStudentById(id));
        return "student-edit";
    }

    @PostMapping("/students/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateStudent(@PathVariable Long id,
                                @Valid @ModelAttribute("student") StudentDto studentDto,
                                BindingResult bindingResult,
                                @RequestParam(value = "studentPhoto", required = false) MultipartFile file,
                                Model model) {
        if (bindingResult.hasErrors()) {
            return "student-edit";
        }
        studentService.updateStudent(id, studentDto, file);
        return "redirect:/students";
    }

    @GetMapping("/students/{id}")
    public String studentDetails(@PathVariable Long id, Model model) {
        model.addAttribute("student", studentService.getStudentById(id));
        return "student-details";
    }

    @PostMapping("/students/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return "redirect:/students";
    }

    @GetMapping("/students/search")
    public String searchStudents() {
        return "student-search";
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public String users(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        return "users";
    }

    @GetMapping("/users/add")
    @PreAuthorize("hasRole('ADMIN')")
    public String showAddUserForm(Model model) {
        model.addAttribute("user", new UserDto());
        return "user-add";
    }

    @PostMapping("/users/add")
    @PreAuthorize("hasRole('ADMIN')")
    public String createUser(@Valid @ModelAttribute("user") UserDto userDto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "user-add";
        }
        userService.createUser(userDto);
        return "redirect:/users";
    }

    @GetMapping("/users/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String showEditUserForm(@PathVariable Long id, Model model) {
        model.addAttribute("user", userService.getUserById(id));
        return "user-edit";
    }

    @PostMapping("/users/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateUser(@PathVariable Long id, @Valid @ModelAttribute("user") UserDto userDto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "user-edit";
        }
        userService.updateUser(id, userDto);
        return "redirect:/users";
    }

    @PostMapping("/users/{id}/toggle")
    @PreAuthorize("hasRole('ADMIN')")
    public String toggleUser(@PathVariable Long id) {
        userService.toggleUserStatus(id);
        return "redirect:/users";
    }
}
