package web.sisos.common.enums;

public enum RequestStatus {

    OPEN("Aberta"),
    HIRED("Contratada"),
    COMPLETED("Concluída"),
    CANCELED("Cancelada");

    private final String label;

    RequestStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

}
