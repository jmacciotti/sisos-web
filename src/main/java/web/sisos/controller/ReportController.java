package web.sisos.controller;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import io.github.wimdeblauwe.htmx.spring.boot.mvc.HtmxRequest;
import jakarta.validation.Valid;
import web.sisos.dto.report.ServiceRequestReportRequest;
import web.sisos.service.ReportService;

@Controller
@RequestMapping("/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/requests")
    public String openServiceRequestsForm(ServiceRequestReportRequest request, HtmxRequest htmxRequest) {
        return htmxRequest.isHtmxRequest() ? "report/service_requests :: content" : "report/service_requests";
    }

    // Returns the PDF, or the form page again when the period is invalid.
    @GetMapping(path = "/requests", params = { "startDate", "endDate" })
    public Object generateServiceRequestsReport(@Valid ServiceRequestReportRequest request, BindingResult result) {
        if (result.hasErrors()) {
            return "report/service_requests";
        }
        byte[] pdf = reportService.generateServiceRequestsReport(request.startDate(), request.endDate());
        ContentDisposition disposition = ContentDisposition.inline()
                .filename("solicitacoes_" + request.startDate() + "_" + request.endDate() + ".pdf")
                .build();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(pdf);
    }

}
