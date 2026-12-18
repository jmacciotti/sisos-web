package web.sisos.common.enums;

public enum Role {

    ADMIN("Administrador"),
    CUSTOMER("Cliente"),
    PROVIDER("Prestador");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

}
