package web.sisos.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import io.github.wimdeblauwe.htmx.spring.boot.mvc.HxRequest;
import web.sisos.service.ServiceProviderService;

@Controller
@RequestMapping("/providers")
public class ServiceProviderController {

    private final ServiceProviderService serviceProviderService;

    public ServiceProviderController(ServiceProviderService serviceProviderService) {
        this.serviceProviderService = serviceProviderService;
    }

    @HxRequest
    @GetMapping("/search")
    public String search(@RequestParam("term") String term, Model model) {
        model.addAttribute("options", serviceProviderService.searchOptions(term));
        return "components/search_options :: options";
    }

}
