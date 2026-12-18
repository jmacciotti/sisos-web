package web.sisos.controller;

import java.security.Principal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import io.github.wimdeblauwe.htmx.spring.boot.mvc.HtmxRequest;
import io.github.wimdeblauwe.htmx.spring.boot.mvc.HxRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import web.sisos.common.enums.RequestStatus;
import web.sisos.common.exception.BusinessRuleException;
import web.sisos.core.web.notification.NotificacaoSweetAlert2;
import web.sisos.core.web.notification.TipoNotificacaoSweetAlert2;
import web.sisos.core.web.pagination.PageWrapper;
import web.sisos.dto.request.ServiceRequestCreateRequest;
import web.sisos.dto.request.ServiceRequestResponse;
import web.sisos.dto.request.ServiceRequestSearchRequest;
import web.sisos.service.CategoryService;
import web.sisos.service.QuoteService;
import web.sisos.service.ServiceRequestService;

@Controller
@RequestMapping("/requests")
public class ServiceRequestController {

    private final ServiceRequestService serviceRequestService;
    private final CategoryService categoryService;
    private final QuoteService quoteService;

    public ServiceRequestController(ServiceRequestService serviceRequestService, CategoryService categoryService,
            QuoteService quoteService) {
        this.serviceRequestService = serviceRequestService;
        this.categoryService = categoryService;
        this.quoteService = quoteService;
    }

    @GetMapping
    public String search(@Valid ServiceRequestSearchRequest request, BindingResult result, Model model,
            @PageableDefault(size = 7) @SortDefault(sort = "requestDate", direction = Sort.Direction.DESC) Pageable pageable,
            HttpServletRequest httpRequest, HtmxRequest htmxRequest, Principal principal) {
        // An invalid filter is not applied: list everything and show the field errors.
        Page<ServiceRequestResponse> page = serviceRequestService.search(result.hasErrors() ? null : request, pageable,
                principal.getName());
        model.addAttribute("page", new PageWrapper<>(page, httpRequest));
        model.addAttribute("categories", categoryService.findAllActive());
        model.addAttribute("statuses", RequestStatus.values());
        return htmxRequest.isHtmxRequest() ? "request/list :: content" : "request/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model, HtmxRequest htmxRequest, Principal principal) {
        model.addAttribute("serviceRequest", serviceRequestService.findVisible(id, principal.getName()));
        model.addAttribute("quotes", quoteService.findVisibleByServiceRequest(id, principal.getName()));
        return htmxRequest.isHtmxRequest() ? "request/detail :: content" : "request/detail";
    }

    @GetMapping("/new")
    public String openCreateForm(ServiceRequestCreateRequest request, Model model, HtmxRequest htmxRequest) {
        model.addAttribute("categories", categoryService.findAllActive());
        return htmxRequest.isHtmxRequest() ? "request/create :: form" : "request/create";
    }

    @HxRequest
    @PostMapping
    public String create(@Valid ServiceRequestCreateRequest request, BindingResult result, Model model,
            RedirectAttributes redirectAttributes, Principal principal) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.findAllActive());
            return "request/create :: form";
        }
        serviceRequestService.save(request, principal.getName());
        redirectAttributes.addFlashAttribute("notificacaoSA2",
                new NotificacaoSweetAlert2("Solicitação registrada com sucesso", TipoNotificacaoSweetAlert2.SUCCESS));
        return "redirect:htmx:location:/requests";
    }

    @HxRequest
    @PostMapping("/{id}/complete")
    public String complete(@PathVariable Long id, RedirectAttributes redirectAttributes, Principal principal) {
        try {
            serviceRequestService.complete(id, principal.getName());
            redirectAttributes.addFlashAttribute("notificacaoSA2",
                    new NotificacaoSweetAlert2("Solicitação concluída com sucesso", TipoNotificacaoSweetAlert2.SUCCESS));
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("notificacaoSA2",
                    new NotificacaoSweetAlert2(e.getMessage(), TipoNotificacaoSweetAlert2.ERROR));
        }
        return "redirect:htmx:location:/requests/" + id;
    }

    @HxRequest
    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, RedirectAttributes redirectAttributes, Principal principal) {
        try {
            serviceRequestService.cancel(id, principal.getName());
            redirectAttributes.addFlashAttribute("notificacaoSA2",
                    new NotificacaoSweetAlert2("Solicitação cancelada com sucesso", TipoNotificacaoSweetAlert2.SUCCESS));
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("notificacaoSA2",
                    new NotificacaoSweetAlert2(e.getMessage(), TipoNotificacaoSweetAlert2.ERROR));
        }
        return "redirect:htmx:location:/requests/" + id;
    }

}
