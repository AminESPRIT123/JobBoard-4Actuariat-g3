package esprit.canditature.DTO;

import java.time.LocalDate;

/** Corps de POST /mic3/candidature/applications. */
public record CandidatureRequest(Long candidateId, Long jobId, String motivation, LocalDate applicationDate) {
}
