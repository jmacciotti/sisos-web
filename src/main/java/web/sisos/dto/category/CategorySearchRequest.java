package web.sisos.dto.category;

public record CategorySearchRequest(Long id, String name, String description) {
    public boolean isEmpty() {
        return id == null &&
               (name == null || name.isBlank()) &&
               (description == null || description.isBlank());
    }
}
