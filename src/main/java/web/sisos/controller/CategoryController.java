package web.sisos.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import io.github.wimdeblauwe.htmx.spring.boot.mvc.HtmxRequest;
import io.github.wimdeblauwe.htmx.spring.boot.mvc.HxRequest;
import web.sisos.dto.category.CategoryCreateRequest;
import web.sisos.dto.category.CategoryResponse;
import web.sisos.dto.category.CategorySearchRequest;
import web.sisos.dto.category.CategoryUpdateRequest;
import web.sisos.service.CategoryService;

@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public String search(CategorySearchRequest request, Model model, HtmxRequest htmxRequest) {
        List<CategoryResponse> categories = categoryService.search(request);
        model.addAttribute("categories", categories);
        return htmxRequest.isHtmxRequest() ? "category/list :: content" : "category/list";
    }

    @GetMapping("/new")
    public String openCreateForm(CategoryCreateRequest request, HtmxRequest htmxRequest) {
        return htmxRequest.isHtmxRequest() ? "category/create :: form" : "category/create";
    }

    @HxRequest
    @PostMapping
    public String create(CategoryCreateRequest request) {
        categoryService.save(request);
        return "redirect:htmx:location:/categories";
    }

    @GetMapping("/{id}/edit")
    public String openEditForm(@PathVariable("id") Long id, Model model, HtmxRequest htmxRequest) {
        CategoryUpdateRequest request = categoryService.findForEdit(id);
        model.addAttribute("categoryUpdateRequest", request);
        model.addAttribute("id", id);
        return htmxRequest.isHtmxRequest() ? "category/edit :: form" : "category/edit";
    }

    @HxRequest
    @PutMapping("/{id}")
    public String update(@PathVariable("id") Long id, CategoryUpdateRequest request) {
        categoryService.update(id, request);
        return "redirect:htmx:location:/categories";
    }

    @HxRequest
    @DeleteMapping("/{id}")
    public String remove(@PathVariable("id") Long id) {
        categoryService.remove(id);
        return "redirect:htmx:location:/categories";
    }

}
