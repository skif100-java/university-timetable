package ua.com.foxminded.university_schedule.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object statusObj = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);

        if (statusObj != null) {
            int statusCde = Integer.parseInt(statusObj.toString());

            if (statusCde == HttpStatus.FORBIDDEN.value()) {
                model.addAttribute("errorMessage", "You do not have access to this page.");
                return "error/403";
            } else if (statusCde == HttpStatus.NOT_FOUND.value()) {
                model.addAttribute("errorMessage", "Page not found.");
                return "error/404";
            } else if (statusCde == HttpStatus.INTERNAL_SERVER_ERROR.value()) {
                model.addAttribute("errorMessage", "Internal server error");
                return "error/500";
            }
        }
        model.addAttribute("errorMessage", "An unexpected error occurred.");
        return "error/general";
    }
}
