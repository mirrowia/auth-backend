package ar.mirrow.auth.domain.model;

public record Role(
        Long id,
        String name,
        String description
) {
}