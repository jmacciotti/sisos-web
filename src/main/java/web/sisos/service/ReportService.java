package web.sisos.service;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRParameter;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import web.sisos.model.Quote;
import web.sisos.model.ServiceRequest;
import web.sisos.repository.QuoteRepository;
import web.sisos.repository.ServiceRequestRepository;

@Service
@Transactional(readOnly = true)
public class ReportService {

    private final ServiceRequestRepository serviceRequestRepository;
    private final QuoteRepository quoteRepository;
    private final JasperReport requestsReport;
    private final JasperReport quotesReport;

    // The reports are compiled once, at startup, so a broken .jrxml stops the application instead of a request.
    public ReportService(ServiceRequestRepository serviceRequestRepository, QuoteRepository quoteRepository) {
        this.serviceRequestRepository = serviceRequestRepository;
        this.quoteRepository = quoteRepository;
        this.requestsReport = compile("reports/service_requests.jrxml");
        this.quotesReport = compile("reports/service_request_quotes.jrxml");
    }

    public byte[] generateServiceRequestsReport(LocalDate startDate, LocalDate endDate) {
        List<ServiceRequest> serviceRequests = serviceRequestRepository.findForReport(startDate, endDate);
        Map<Long, List<Quote>> quotesByRequest = quoteRepository.findForReport(startDate, endDate).stream()
                .collect(Collectors.groupingBy(quote -> quote.getServiceRequest().getId()));

        Map<String, Object> parameters = new HashMap<>();
        parameters.put("START_DATE", startDate);
        parameters.put("END_DATE", endDate);
        parameters.put("QUOTES_REPORT", quotesReport);
        parameters.put("QUOTES_BY_REQUEST", quotesByRequest);
        parameters.put(JRParameter.REPORT_LOCALE, Locale.of("pt", "BR"));

        try {
            JasperPrint print = JasperFillManager.fillReport(requestsReport, parameters,
                    new JRBeanCollectionDataSource(serviceRequests));
            return JasperExportManager.exportReportToPdf(print);
        } catch (JRException e) {
            throw new IllegalStateException("Não foi possível gerar o relatório de solicitações", e);
        }
    }

    private JasperReport compile(String path) {
        try (InputStream jrxml = new ClassPathResource(path).getInputStream()) {
            return JasperCompileManager.compileReport(jrxml);
        } catch (IOException | JRException e) {
            throw new IllegalStateException("Não foi possível compilar o relatório " + path, e);
        }
    }

}
