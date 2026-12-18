package web.sisos.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import io.github.wimdeblauwe.htmx.spring.boot.mvc.HtmxRequest;
import io.github.wimdeblauwe.htmx.spring.boot.mvc.HxRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import web.sisos.common.exception.BusinessRuleException;
import web.sisos.core.web.notification.NotificacaoSweetAlert2;
import web.sisos.core.web.notification.TipoNotificacaoSweetAlert2;
import web.sisos.core.web.pagination.PageWrapper;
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
    public String search(CategorySearchRequest request, Model model,
            @PageableDefault(size = 7) @SortDefault(sort = "id", direction = Sort.Direction.ASC) Pageable pageable,
            HttpServletRequest httpRequest, HtmxRequest htmxRequest) {
        Page<CategoryResponse> page = categoryService.search(request, pageable);
        model.addAttribute("page", new PageWrapper<>(page, httpRequest));
        return htmxRequest.isHtmxRequest() ? "category/list :: content" : "category/list";
    }

    @GetMapping("/new")
    public String openCreateForm(CategoryCreateRequest request, HtmxRequest htmxRequest) {
        return htmxRequest.isHtmxRequest() ? "category/create :: form" : "category/create";
    }

    @HxRequest
    @PostMapping
    public String create(@Valid CategoryCreateRequest request, BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "category/create :: form";
        }
        categoryService.save(request);
        redirectAttributes.addFlashAttribute("notificacaoSA2",
                new NotificacaoSweetAlert2("Categoria cadastrada com sucesso", TipoNotificacaoSweetAlert2.SUCCESS));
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
    public String update(@PathVariable("id") Long id, @Valid CategoryUpdateRequest request, BindingResult result,
            Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("id", id);
            return "category/edit :: form";
        }
        categoryService.update(id, request);
        redirectAttributes.addFlashAttribute("notificacaoSA2",
                new NotificacaoSweetAlert2("Categoria alterada com sucesso", TipoNotificacaoSweetAlert2.SUCCESS));
        return "redirect:htmx:location:/categories";
    }

    @HxRequest
    @DeleteMapping("/{id}")
    public String remove(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.remove(id);
            redirectAttributes.addFlashAttribute("notificacaoSA2",
                    new NotificacaoSweetAlert2("Categoria removida com sucesso", TipoNotificacaoSweetAlert2.SUCCESS));
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("notificacaoSA2",
                    new NotificacaoSweetAlert2(e.getMessage(), TipoNotificacaoSweetAlert2.ERROR));
        }
        return "redirect:htmx:location:/categories";
    }

}
