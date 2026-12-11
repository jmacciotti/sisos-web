package web.controlevacinacao.core.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import io.github.wimdeblauwe.htmx.spring.boot.mvc.HtmxRequest;

@Controller
public class LayoutController {

    @GetMapping({"/", "/index.html"})
    public String index(HtmxRequest htmxRequest) {
        return htmxRequest.isHtmxRequest() ? "index :: conteudo" : "index";
    }

    @GetMapping("/layout/header-atualizado")
    public String obterHeaderAtualizado() {
        // Retorna o fragmento específico que contém os botões de login/logout
        return "layout/fragments/header :: usuariologinlogout";
    }

    @GetMapping("/layout/menu-atualizado")
    public String obterMenuAtualizado() {
        // Retorna o fragmento específico que contém o menu
        return "layout/fragments/menu :: menu";
    }
}
