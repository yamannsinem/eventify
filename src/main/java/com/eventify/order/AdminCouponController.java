package com.eventify.order;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/coupons")
public class AdminCouponController {

    private final CouponService couponService;

    public AdminCouponController(CouponService couponService) {
        this.couponService = couponService;
    }

    @GetMapping
    public String list(Model model) {
        CouponForm form = new CouponForm();
        form.setDiscountPercent(10);
        form.setMaxUses(100);
        form.setValidUntil(couponService.today().plusDays(30));
        model.addAttribute("form", form);
        return page(model);
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") CouponForm form,
                         BindingResult result,
                         Authentication authentication,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return page(model);
        }
        try {
            Coupon coupon = couponService.create(form, authentication.getName());
            redirectAttributes.addFlashAttribute("success", coupon.getCode() + " kuponu oluşturuldu.");
        } catch (CouponException e) {
            result.rejectValue(e.getField(), "coupon.invalid", e.getMessage());
            return page(model);
        }
        return "redirect:/admin/coupons";
    }

    @PostMapping("/{id}/activate")
    public String activate(@PathVariable Long id, Authentication authentication, RedirectAttributes redirectAttributes) {
        Coupon coupon = couponService.setActive(id, true, authentication.getName());
        redirectAttributes.addFlashAttribute("success", coupon.getCode() + " kuponu yeniden açıldı.");
        return "redirect:/admin/coupons";
    }

    @PostMapping("/{id}/deactivate")
    public String deactivate(@PathVariable Long id, Authentication authentication, RedirectAttributes redirectAttributes) {
        Coupon coupon = couponService.setActive(id, false, authentication.getName());
        redirectAttributes.addFlashAttribute("success", coupon.getCode() + " kuponu kapatıldı.");
        return "redirect:/admin/coupons";
    }

    private String page(Model model) {
        model.addAttribute("coupons", couponService.findAll());
        model.addAttribute("today", couponService.today());
        return "admin/coupons";
    }
}
