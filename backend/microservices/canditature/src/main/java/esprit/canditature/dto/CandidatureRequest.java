package esprit.canditature.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CandidatureRequest(
        @NotNull @Positive Long candidateId,
        @NotNull @Positive Long jobId,
        @NotBlank @Size(max = 2000) String motivation,
        @PastOrPresent LocalDate applicationDate) {
}
