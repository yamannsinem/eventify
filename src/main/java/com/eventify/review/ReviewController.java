package com.eventify.review;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping("/events/{id}/reviews")
    public String add(@PathVariable Long id,
                      @Valid @ModelAttribute ReviewForm form,
                      BindingResult result,
                      Authentication authentication,
                      RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            String message = result.hasFieldErrors("rating")
                    ? "Puan 1 ile 5 arasında olmalı."
                    : result.getAllErrors().get(0).getDefaultMessage();
            redirectAttributes.addFlashAttribute("reviewError", message);
            return redirectToReviews(id);
        }
        try {
            reviewService.add(id, authentication.getName(), form);
            redirectAttributes.addFlashAttribute("reviewSuccess", "Değerlendirmen eklendi, teşekkürler.");
        } catch (ReviewException e) {
            redirectAttributes.addFlashAttribute("reviewError", e.getMessage());
        }
        return redirectToReviews(id);
    }

    @PostMapping("/reviews/{id}/delete")
    public String delete(@PathVariable Long id, Authentication authentication, RedirectAttributes redirectAttributes) {
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        Long eventId = reviewService.delete(id, authentication.getName(), admin);
        redirectAttributes.addFlashAttribute("reviewSuccess", "Yorum silindi.");
        return redirectToReviews(eventId);
    }

    private static String redirectToReviews(Long eventId) {
        return "redirect:/events/" + eventId + "#yorumlar";
    }
}
