package com.example.pcconfigurator.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EntityNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(EntityNotFoundException ex, HttpServletRequest request, Model model) {
        log.warn("Not found: {} path={}", ex.getMessage(), request.getRequestURI());
        model.addAttribute("status", 404);
        model.addAttribute("error", "Объект не найден");
        model.addAttribute("message", ex.getMessage());
        model.addAttribute("path", request.getRequestURI());
        return "error";
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class, BusinessValidationException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleValidation(Exception ex, HttpServletRequest request, Model model) {
        log.warn("Validation error: {} path={}", ex.getMessage(), request.getRequestURI());
        model.addAttribute("status", 400);
        model.addAttribute("error", "Ошибка валидации");
        model.addAttribute("message", ex.getMessage());
        model.addAttribute("path", request.getRequestURI());
        return "error";
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleAccessDenied(AccessDeniedException ex, HttpServletRequest request, Model model) {
        log.warn("Access denied: {} path={}", ex.getMessage(), request.getRequestURI());
        model.addAttribute("status", 403);
        model.addAttribute("error", "Доступ запрещен");
        model.addAttribute("message", "У вас недостаточно прав для доступа к этой странице.");
        model.addAttribute("path", request.getRequestURI());
        return "error/403";
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleGeneric(Exception ex, HttpServletRequest request, Model model) {
        log.error("Unhandled error on path={}", request.getRequestURI(), ex);
        model.addAttribute("status", 500);
        model.addAttribute("error", "Внутренняя ошибка сервера");
        model.addAttribute("message", ex.getMessage());
        model.addAttribute("path", request.getRequestURI());
        return "error";
    }
}
