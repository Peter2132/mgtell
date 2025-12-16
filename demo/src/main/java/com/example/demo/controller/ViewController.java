package com.example.demo.controller;

import com.example.demo.dto.RegistrationDto;
import com.example.demo.model.*;
import com.example.demo.repository.BrandRepository;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.RoleRepository;
import com.example.demo.exception.UserAlreadyExistsException;
import com.example.demo.service.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collection;
import java.util.List;

@Controller
@AllArgsConstructor
public class ViewController {
    private final UserService userService;
    private final PhoneService phoneService;
    private final OrderService orderService;
    private final RoleRepository roleRepository;
    private final BrandRepository brandRepository;
    private final CategoryRepository categoryRepository;

    @GetMapping("/")
    public String home() {
        return "redirect:/welcome";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "access-denied";
    }

    @GetMapping("/welcome")
    public String welcome(Model model) {
        List<Phone> phones = phoneService.getAvailablePhones();
        model.addAttribute("phones", phones);
        return "welcome";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("user", new RegistrationDto());
        return "register";
    }



    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("user") RegistrationDto registrationDto,
                           BindingResult result,
                           Model model,
                           HttpServletRequest request) {
        if (result.hasErrors()) {
            return "register";
        }

        if (!registrationDto.getPassword().equals(registrationDto.getConfirmPassword())) {
            model.addAttribute("passwordError", "Пароли не совпадают");
            return "register";
        }

        try {
            User user = new User();
            user.setUsername(registrationDto.getUsername());
            user.setPassword(registrationDto.getPassword());
            user.setName(registrationDto.getName());
            user.setEmail(registrationDto.getEmail());
            user.setPhone(registrationDto.getPhone());
            user.setAddress(registrationDto.getAddress());

            userService.registerNewUser(user);

            return "redirect:/login?registered";
        } catch (Exception e) {

            request.setAttribute("message", e.getMessage());
            return "error-register";
        }
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();


        Collection<? extends GrantedAuthority> authorities = auth.getAuthorities();


        boolean isAdmin = false;
        boolean isManager = false;
        boolean isUser = false;

        for (GrantedAuthority authority : authorities) {
            String role = authority.getAuthority();
            if (role.equals("ROLE_ADMIN")) {
                isAdmin = true;
            }
            if (role.equals("ROLE_MANAGER")) {
                isManager = true;
            }
            if (role.equals("ROLE_USER")) {
                isUser = true;
            }
        }

        model.addAttribute("username", username);
        model.addAttribute("isAdmin", isAdmin);
        model.addAttribute("isManager", isManager);
        model.addAttribute("isUser", isUser);

        return "dashboard";
    }

    @GetMapping("/phones")
    public String phones(Model model) {
        List<Phone> phones = phoneService.getAllPhones();
        List<Brand> brands = brandRepository.findAll();
        List<Category> categories = categoryRepository.findAll();

        // Проверяем роль для отображения кнопок админа
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(g -> g.getAuthority().equals("ROLE_ADMIN"));

        model.addAttribute("phones", phones);
        model.addAttribute("brands", brands);
        model.addAttribute("categories", categories);
        model.addAttribute("isAdmin", isAdmin);

        return "phones/list";
    }

    @GetMapping("/phones/{id}")
    public String phoneDetails(@PathVariable Long id, Model model) {
        Phone phone = phoneService.getPhoneById(id);
        model.addAttribute("phone", phone);
        return "phones/details";
    }

    @GetMapping("/error-register")
    public String errorRegister(@RequestParam(value = "message", required = false) String message,
                                Model model) {
        if (message != null) {
            model.addAttribute("message", message);
        }
        return "error-register";
    }



}