package com.eventify.event;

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
@RequestMapping("/admin/categories")
public class AdminCategoryController {

    private final CatalogService catalogService;

    public AdminCategoryController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    public String list(Model model) {
        CategoryForm form = new CategoryForm();
        form.setImageName(CatalogService.IMAGES.get(0));
        model.addAttribute("form", form);
        return page(model);
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") CategoryForm form,
                         BindingResult result,
                         Authentication authentication,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return page(model);
        }
        try {
            Category category = catalogService.createCategory(form, authentication.getName());
            redirectAttributes.addFlashAttribute("success", category.getName() + " kategorisi eklendi.");
        } catch (DuplicateNameException e) {
            result.rejectValue("name", "name.duplicate", e.getMessage());
            return page(model);
        }
        return "redirect:/admin/categories";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, Authentication authentication, RedirectAttributes redirectAttributes) {
        try {
            catalogService.deleteCategory(id, authentication.getName());
            redirectAttributes.addFlashAttribute("success", "Kategori silindi.");
        } catch (CategoryInUseException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/categories";
    }

    private String page(Model model) {
        model.addAttribute("categories", catalogService.findCategories());
        model.addAttribute("images", CatalogService.IMAGES);
        return "admin/categories";
    }
}
