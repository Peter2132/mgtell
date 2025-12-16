package com.example.demo.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ErrorPageController implements ErrorController {

    @GetMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {

        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        Object errorMessage = request.getAttribute(RequestDispatcher.ERROR_MESSAGE);
        Object exception = request.getAttribute(RequestDispatcher.ERROR_EXCEPTION);

        if (status != null) {
            int statusCode = Integer.parseInt(status.toString());


            model.addAttribute("status", statusCode);
            model.addAttribute("error", getErrorTitle(statusCode));
            model.addAttribute("message", errorMessage != null ? errorMessage : getErrorMessage(statusCode));

            if (exception != null && exception instanceof Exception) {
                model.addAttribute("exception", ((Exception) exception).getMessage());
            }
        } else {

            model.addAttribute("status", 500);
            model.addAttribute("error", "Внутренняя ошибка сервера");
            model.addAttribute("message", "Произошла непредвиденная ошибка");
        }

        return "error";
    }

    private String getErrorTitle(int statusCode) {
        return switch (statusCode) {
            case 400 -> "Неверный запрос";
            case 401 -> "Не авторизован";
            case 403 -> "Доступ запрещен";
            case 404 -> "Страница не найдена";
            case 405 -> "Метод не разрешен";
            case 409 -> "Конфликт";
            case 500 -> "Внутренняя ошибка сервера";
            case 503 -> "Сервис недоступен";
            default -> "Ошибка";
        };
    }

    private String getErrorMessage(int statusCode) {
        return switch (statusCode) {
            case 400 -> "Сервер не смог понять запрос из-за неверного синтаксиса.";
            case 401 -> "Для доступа к этой странице требуется авторизация.";
            case 403 -> "У вас нет прав для доступа к этой странице.";
            case 404 -> "Запрашиваемая страница не найдена.";
            case 405 -> "Использованный метод HTTP не разрешен для этого ресурса.";
            case 409 -> "Произошел конфликт при обработке запроса.";
            case 500 -> "На сервере произошла внутренняя ошибка.";
            case 503 -> "Сервер временно недоступен.";
            default -> "Произошла ошибка при обработке запроса.";
        };
    }
}