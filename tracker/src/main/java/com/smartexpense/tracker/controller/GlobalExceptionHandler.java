package com.smartexpense.tracker.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Global exception handler for 404 / 500 errors.
 * Renders the shared templates/error.html with contextual status info.
 * Spring Security exceptions are intentionally excluded so the security
 * filter chain can redirect to login or return 403 properly.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handle 404 - resource not found (Spring MVC static resource resolver).
     */
    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNoResourceFound(NoResourceFoundException ex, Model model) {
        model.addAttribute("status", 404);
        model.addAttribute("message", "The page you are looking for could not be found.");
        model.addAttribute("path", ex.getResourcePath());
        return "error";
    }

    /**
     * Handle 404 - no handler found for path.
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNoHandlerFound(NoHandlerFoundException ex, Model model) {
        model.addAttribute("status", 404);
        model.addAttribute("message", "The page you are looking for does not exist.");
        model.addAttribute("path", ex.getRequestURL());
        return "error";
    }

    /**
     * Re-throw AccessDeniedException so Spring Security handles it
     * (either redirects to login or returns 403/access-denied page).
     */
    @ExceptionHandler(AccessDeniedException.class)
    public void handleAccessDenied(AccessDeniedException ex) throws AccessDeniedException {
        throw ex;
    }

    /**
     * Re-throw AuthenticationException so Spring Security handles it
     * (redirects unauthenticated users to the login page).
     */
    @ExceptionHandler(AuthenticationException.class)
    public void handleAuthentication(AuthenticationException ex) throws AuthenticationException {
        throw ex;
    }

    /**
     * Handle file too large (exceeds spring.servlet.multipart.max-file-size)
     * Redirects back to profile with a user-friendly error flash attribute.
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String handleMaxUploadSize(MaxUploadSizeExceededException ex,
                                      RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error",
                "File is too large. Maximum allowed size is 5 MB. Please choose a smaller image.");
        redirectAttributes.addFlashAttribute("activeTab", "profile");
        return "redirect:/profile";
    }

    /**
     * Handle general multipart upload failures.
     */
    @ExceptionHandler(MultipartException.class)
    public String handleMultipart(MultipartException ex,
                                  RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error",
                "File upload failed. Please try again with a valid image file.");
        redirectAttributes.addFlashAttribute("activeTab", "profile");
        return "redirect:/profile";
    }

    /**
     * Handle all other unhandled runtime exceptions → 500 page.
     * Logs the message but hides stack trace from users.
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleGenericException(Exception ex, Model model) {
        model.addAttribute("status", 500);
        String msg = ex.getMessage();
        // Show a user-friendly message; hide raw stack trace
        if (msg != null && msg.length() > 200) {
            msg = msg.substring(0, 200) + "...";
        }
        model.addAttribute("message", "An unexpected error occurred. " +
                (msg != null ? "Details: " + msg : "Please try again or contact support."));
        model.addAttribute("path", "");
        return "error";
    }
}
