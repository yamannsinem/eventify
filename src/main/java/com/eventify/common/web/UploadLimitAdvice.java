package com.eventify.common.web;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice
public class UploadLimitAdvice {

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String tooLarge(RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("avatarError", "Fotoğraf en fazla 2 MB olabilir.");
        return "redirect:/me/profile";
    }
}
