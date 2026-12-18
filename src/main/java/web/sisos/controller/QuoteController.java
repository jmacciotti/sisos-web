package web.sisos.controller;

import java.security.Principal;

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
import jakarta.validation.Valid;
import web.sisos.common.exception.BusinessRuleException;
import web.sisos.core.web.notification.NotificacaoSweetAlert2;
import web.sisos.core.web.notification.TipoNotificacaoSweetAlert2;
import web.sisos.dto.quote.QuoteCreateRequest;
import web.sisos.service.QuoteService;
import web.sisos.service.ServiceRequestService;

@Controller
@RequestMapping("/requests/{requestId}/quotes")
public class QuoteController {

    private final QuoteService quoteService;
    private final ServiceRequestService serviceRequestService;

    public QuoteController(QuoteService quoteService, ServiceRequestService serviceRequestService) {
        this.quoteService = quoteService;
        this.serviceRequestService = serviceRequestService;
    }

    @GetMapping("/new")
    public String openCreateForm(@PathVariable Long requestId, QuoteCreateRequest request, Model model,
            HtmxRequest htmxRequest, RedirectAttributes redirectAttributes, Principal principal) {
        try {
            model.addAttribute("serviceRequest", serviceRequestService.findOpenVisible(requestId, principal.getName()));
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("notificacaoSA2",
                    new NotificacaoSweetAlert2(e.getMessage(), TipoNotificacaoSweetAlert2.ERROR));
            return htmxRequest.isHtmxRequest() ? "redirect:htmx:location:/requests" : "redirect:/requests";
        }
        return htmxRequest.isHtmxRequest() ? "quote/create :: form" : "quote/create";
    }

    @HxRequest
    @PostMapping
    public String create(@PathVariable Long requestId, @Valid QuoteCreateRequest request, BindingResult result,
            Model model, RedirectAttributes redirectAttributes, Principal principal) {
        if (!result.hasErrors()) {
            try {
                quoteService.save(requestId, request, principal.getName());
                redirectAttributes.addFlashAttribute("notificacaoSA2",
                        new NotificacaoSweetAlert2("Orçamento registrado com sucesso", TipoNotificacaoSweetAlert2.SUCCESS));
                return "redirect:htmx:location:/requests";
            } catch (BusinessRuleException e) {
                result.reject("businessRule", e.getMessage());
            }
        }
        model.addAttribute("serviceRequest", serviceRequestService.findVisible(requestId, principal.getName()));
        return "quote/create :: form";
    }

    @HxRequest
    @PostMapping("/{id}/accept")
    public String accept(@PathVariable Long requestId, @PathVariable Long id, RedirectAttributes redirectAttributes,
            Principal principal) {
        try {
            quoteService.accept(requestId, id, principal.getName());
            redirectAttributes.addFlashAttribute("notificacaoSA2",
                    new NotificacaoSweetAlert2("Orçamento aceito com sucesso", TipoNotificacaoSweetAlert2.SUCCESS));
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("notificacaoSA2",
                    new NotificacaoSweetAlert2(e.getMessage(), TipoNotificacaoSweetAlert2.ERROR));
        }
        return "redirect:htmx:location:/requests/" + requestId;
    }

}
