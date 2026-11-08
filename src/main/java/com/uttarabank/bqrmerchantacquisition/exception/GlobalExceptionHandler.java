package com.uttarabank.bqrmerchantacquisition.exception;

import com.uttarabank.bqrmerchantacquisition.common.dto.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private boolean isJsonOrAjaxRequest(HttpServletRequest request) {
        String acceptHeader = request.getHeader("Accept");
        String requestedWith = request.getHeader("X-Requested-With");
        String uri = request.getRequestURI();

        return (acceptHeader != null && acceptHeader.contains("application/json"))
                || "XMLHttpRequest".equalsIgnoreCase(requestedWith)
                || uri.startsWith("/api/")
                || uri.contains("/items")
                || uri.contains("/status");
    }

    /**
     * 1. Resource Not Found (404)
     */
    @ExceptionHandler({ResourceNotFoundException.class, NoResourceFoundException.class})
    public Object handleNotFound(Exception ex, HttpServletRequest request, HttpServletResponse response) {
        String uri = request.getRequestURI();
        boolean isStaticOrProbe = (ex instanceof NoResourceFoundException)
                || uri.startsWith("/.well-known")
                || uri.endsWith(".map")
                || uri.endsWith("favicon.ico");

        if (isStaticOrProbe) {
            log.debug("Static resource or browser probe not found [{}]: {}", uri, ex.getMessage());
        } else {
            log.warn("Resource not found [{}]: {}", uri, ex.getMessage());
        }

        if (isJsonOrAjaxRequest(request) || uri.startsWith("/.well-known")) {
            ApiErrorResponse error = new ApiErrorResponse(HttpStatus.NOT_FOUND.value(), "Not Found", ex.getMessage(), uri);
            return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
        }
        response.setStatus(HttpStatus.NOT_FOUND.value());
        ModelAndView mav = new ModelAndView("error/404");
        mav.addObject("errorMessage", ex.getMessage());
        mav.addObject("status", 404);
        return mav;
    }

    /**
     * 2. Security & Access Denied (403)
     */
    @ExceptionHandler(AccessDeniedException.class)
    public Object handleAccessDenied(AccessDeniedException ex, HttpServletRequest request, HttpServletResponse response) {
        log.warn("Access denied for user on URI [{}]: {}", request.getRequestURI(), ex.getMessage());
        if (isJsonOrAjaxRequest(request)) {
            ApiErrorResponse error = new ApiErrorResponse(HttpStatus.FORBIDDEN.value(), "Forbidden", "Access Denied: You do not have sufficient permissions.", request.getRequestURI());
            return new ResponseEntity<>(error, HttpStatus.FORBIDDEN);
        }
        response.setStatus(HttpStatus.FORBIDDEN.value());
        ModelAndView mav = new ModelAndView("error/403");
        mav.addObject("errorMessage", "Access Denied: You are not authorized to access this resource or perform this action.");
        mav.addObject("status", 403);
        return mav;
    }

    /**
     * 3. File Upload Size Limit Exceeded (413 / Flash)
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public Object handleMaxSizeException(MaxUploadSizeExceededException ex, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        String msg = "The uploaded file exceeds the maximum allowed size limit (Max 10 MB for supporting documents, 1 MB for application form).";
        log.warn("File upload size exceeded on [{}]: {}", request.getRequestURI(), ex.getMessage());

        if (isJsonOrAjaxRequest(request)) {
            ApiErrorResponse error = new ApiErrorResponse(HttpStatus.PAYLOAD_TOO_LARGE.value(), "Payload Too Large", msg, request.getRequestURI());
            return new ResponseEntity<>(error, HttpStatus.PAYLOAD_TOO_LARGE);
        }

        String referer = request.getHeader("Referer");
        if (referer != null && !referer.isEmpty() && redirectAttributes != null) {
            redirectAttributes.addFlashAttribute("errorMessage", msg);
            return "redirect:" + referer;
        }

        ModelAndView mav = new ModelAndView("error/413");
        mav.addObject("errorMessage", msg);
        mav.addObject("status", 413);
        return mav;
    }

    /**
     * 4. Business & Validation Rule Violations
     */
    @ExceptionHandler({BusinessException.class, IllegalArgumentException.class, IllegalStateException.class})
    public Object handleBusinessException(RuntimeException ex, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        log.warn("Business rule failure on [{}]: {}", request.getRequestURI(), ex.getMessage());

        if (isJsonOrAjaxRequest(request)) {
            ApiErrorResponse error = new ApiErrorResponse(HttpStatus.BAD_REQUEST.value(), "Bad Request", ex.getMessage(), request.getRequestURI());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }

        String referer = request.getHeader("Referer");
        if (referer != null && !referer.isEmpty() && redirectAttributes != null) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:" + referer;
        }

        ModelAndView mav = new ModelAndView("error/500");
        mav.addObject("errorMessage", ex.getMessage());
        mav.addObject("status", 400);
        return mav;
    }

    /**
     * 5. Form Binding & DTO Validation Errors
     */
    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public Object handleValidationExceptions(Exception ex, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        Map<String, String> fieldErrors = new HashMap<>();

        if (ex instanceof MethodArgumentNotValidException manv) {
            manv.getBindingResult().getAllErrors().forEach(error -> {
                String fieldName = error instanceof FieldError fe ? fe.getField() : error.getObjectName();
                fieldErrors.put(fieldName, error.getDefaultMessage());
            });
        } else if (ex instanceof BindException be) {
            be.getBindingResult().getAllErrors().forEach(error -> {
                String fieldName = error instanceof FieldError fe ? fe.getField() : error.getObjectName();
                fieldErrors.put(fieldName, error.getDefaultMessage());
            });
        }

        log.warn("Validation error on [{}]: {}", request.getRequestURI(), fieldErrors);

        if (isJsonOrAjaxRequest(request)) {
            ApiErrorResponse error = new ApiErrorResponse(HttpStatus.BAD_REQUEST.value(), "Validation Failed", "One or more input fields are invalid.", request.getRequestURI(), fieldErrors);
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }

        String firstErrorMessage = fieldErrors.values().stream().findFirst().orElse("Invalid form input.");
        String referer = request.getHeader("Referer");
        if (referer != null && !referer.isEmpty() && redirectAttributes != null) {
            redirectAttributes.addFlashAttribute("errorMessage", firstErrorMessage);
            return "redirect:" + referer;
        }

        ModelAndView mav = new ModelAndView("error/500");
        mav.addObject("errorMessage", firstErrorMessage);
        mav.addObject("status", 400);
        return mav;
    }

    /**
     * 6. Database Constraints & Data Integrity Violations
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public Object handleDataIntegrityViolation(DataIntegrityViolationException ex, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        String friendlyMessage = ErrorMessageUtil.toUserFriendlyMessage(ex);
        log.error("Database integrity violation on [{}]: {}", request.getRequestURI(), ex.getMessage());

        if (isJsonOrAjaxRequest(request)) {
            ApiErrorResponse error = new ApiErrorResponse(HttpStatus.CONFLICT.value(), "Data Conflict", friendlyMessage, request.getRequestURI());
            return new ResponseEntity<>(error, HttpStatus.CONFLICT);
        }

        String referer = request.getHeader("Referer");
        if (referer != null && !referer.isEmpty() && redirectAttributes != null) {
            redirectAttributes.addFlashAttribute("errorMessage", friendlyMessage);
            return "redirect:" + referer;
        }

        ModelAndView mav = new ModelAndView("error/500");
        mav.addObject("errorMessage", friendlyMessage);
        mav.addObject("status", 409);
        return mav;
    }

    /**
     * 7. Fallback Unhandled Global Exception (500)
     */
    @ExceptionHandler(Exception.class)
    public Object handleGenericException(Exception ex, HttpServletRequest request, HttpServletResponse response) {
        log.error("Unhandled system exception occurred on [" + request.getRequestURI() + "]: ", ex);

        if (isJsonOrAjaxRequest(request)) {
            ApiErrorResponse error = new ApiErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Internal Server Error", "An unexpected error occurred. Please contact IT support.", request.getRequestURI());
            return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        ModelAndView mav = new ModelAndView("error/500");
        mav.addObject("errorMessage", "An unexpected system error occurred. Please try again or contact IT support if problem persists.");
        mav.addObject("status", 500);
        return mav;
    }
}

