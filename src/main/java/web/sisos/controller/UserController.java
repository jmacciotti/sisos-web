package web.sisos.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import io.github.wimdeblauwe.htmx.spring.boot.mvc.HtmxRequest;
import io.github.wimdeblauwe.htmx.spring.boot.mvc.HxRequest;
import jakarta.validation.Valid;
import web.sisos.common.enums.Role;
import web.sisos.core.web.notification.NotificacaoSweetAlert2;
import web.sisos.core.web.notification.TipoNotificacaoSweetAlert2;
import web.sisos.dto.user.UserCreateRequest;
import web.sisos.service.CategoryService;
import web.sisos.service.UserService;

@Controller
@RequestMapping("/users")
public class UserController {

    private final UserService userService;
    private final CategoryService categoryService;

    public UserController(UserService userService, CategoryService categoryService) {
        this.userService = userService;
        this.categoryService = categoryService;
    }

    @GetMapping("/new")
    public String openCreateForm(UserCreateRequest request, Model model, HtmxRequest htmxRequest) {
        addFormOptions(model);
        return htmxRequest.isHtmxRequest() ? "user/create :: form" : "user/create";
    }

    @HxRequest
    @PostMapping
    public String create(@Valid UserCreateRequest request, BindingResult result, Model model,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            addFormOptions(model);
            return "user/create :: form";
        }
        userService.save(request);
        redirectAttributes.addFlashAttribute("notificacaoSA2",
                new NotificacaoSweetAlert2("Usuário cadastrado com sucesso", TipoNotificacaoSweetAlert2.SUCCESS));
        return "redirect:htmx:location:/users/new";
    }

    private void addFormOptions(Model model) {
        model.addAttribute("roles", Role.values());
        model.addAttribute("categories", categoryService.findAllActive());
    }

}
