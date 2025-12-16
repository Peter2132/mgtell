package com.example.demo.controller;

import com.example.demo.config.MyUserDetails;
import com.example.demo.model.Order;
import com.example.demo.model.User;
import com.example.demo.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/user")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
public class UserController {

    private final OrderService orderService;

    @GetMapping("/orders")
    public String myOrders(@AuthenticationPrincipal MyUserDetails userDetails,
                           Model model) {

        User user = userDetails.getUser();
        List<Order> orders = orderService.getOrdersByUser(user.getId());

        model.addAttribute("orders", orders);
        model.addAttribute("title", "Мои заказы");

        return "user/orders";
    }

    @GetMapping("/orders/{id}")
    public String orderDetails(@PathVariable Long id,
                               @AuthenticationPrincipal MyUserDetails userDetails,
                               Model model) {

        User currentUser = userDetails.getUser();
        Order order = orderService.getOrderById(id);

        if (!order.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Нет доступа к заказу");
        }

        model.addAttribute("order", order);
        return "user/order-details";
    }


}
