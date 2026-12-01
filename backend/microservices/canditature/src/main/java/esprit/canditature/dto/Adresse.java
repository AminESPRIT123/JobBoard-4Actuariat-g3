package esprit.canditature.dto;

public record Adresse(
        Long id,
        String street,
        String houseNumber,
        String zipCode,
        Long candidateId
) {}