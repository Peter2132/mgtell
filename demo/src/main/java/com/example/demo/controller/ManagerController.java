package com.example.demo.controller;

import com.example.demo.model.Order;
import com.example.demo.model.Review;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.service.OrderService;
import com.example.demo.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/manager")
@RequiredArgsConstructor
@PreAuthorize("hasRole('MANAGER')")
public class ManagerController {
    private final OrderService orderService;
    private final ReviewService reviewService;
    private final CategoryRepository categoryRepository;

    @GetMapping("/dashboard")
    public String managerDashboard(Model model) {
        List<Order> orders = orderService.getAllOrders();
        long pendingOrders = orders.stream()
                .filter(o -> o.getStatus().equals("PENDING"))
                .count();

        model.addAttribute("totalOrders", orders.size());
        model.addAttribute("pendingOrders", pendingOrders);

        long totalReviews = reviewService.getTotalReviews();
        double averageRating = reviewService.getAverageRating();
        model.addAttribute("totalReviews", totalReviews);
        model.addAttribute("averageRating", String.format("%.1f", averageRating));

        return "manager/dashboard";
    }

    @GetMapping("/orders")
    public String manageOrders(Model model) {
        List<Order> orders = orderService.getAllOrders();
        model.addAttribute("orders", orders);
        return "manager/orders";
    }

    @GetMapping("/reviews")
    public String manageReviews(Model model) {
        return "manager/reviews";
    }

    @GetMapping("/categories")
    public String manageCategories(Model model) {
        return "manager/categories";
    }

    @GetMapping("/brands")
    public String manageBrands(Model model) {
        return "manager/brands";
    }
}