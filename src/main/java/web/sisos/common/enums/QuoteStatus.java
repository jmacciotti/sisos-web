package web.sisos.common.enums;

public enum QuoteStatus {

    PENDING("Pendente"),
    ACCEPTED("Aceito"),
    REJECTED("Recusado");

    private final String label;

    QuoteStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

}
