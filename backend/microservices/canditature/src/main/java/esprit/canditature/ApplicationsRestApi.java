package esprit.canditature;

import esprit.canditature.dto.CandidateurResponce;
import esprit.canditature.dto.CandidatureRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/mic3/candidature/applications")
public class ApplicationsRestApi {
    private final CandidatureService service;

    public ApplicationsRestApi(CandidatureService service) {
        this.service = service;
    }

    @GetMapping
    public List<ApplicationDetails> lister(@RequestParam(required = false) Long candidateId,
                                            @RequestParam(required = false) Long jobId) {
        return service.lister(candidateId, jobId).stream().map(ApplicationDetails::from).toList();
    }

    @GetMapping("/{id}")
    public CandidateurResponce afficher(@PathVariable Long id) {
        return service.afficher(id);
    }

    @PostMapping
    public ResponseEntity<ApplicationDetails> creer(@Valid @RequestBody CandidatureRequest demande) {
        ApplicationDetails candidature = ApplicationDetails.from(service.creer(demande));
        URI location = URI.create("/mic3/candidature/applications/" + candidature.id());
        return ResponseEntity.created(location).body(candidature);
    }

    @PutMapping("/{id}")
    public ApplicationDetails modifier(@PathVariable Long id, @Valid @RequestBody Modification demande) {
        if (demande.motivation() == null && demande.applicationDate() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Indiquer une motivation ou une date");
        }
        return ApplicationDetails.from(service.modifier(id, demande.motivation(), demande.applicationDate()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }

    public record Modification(
            @Pattern(regexp = "(?s).*\\S.*") @Size(max = 2000) String motivation,
            @PastOrPresent LocalDate applicationDate) {
    }

    public record ApplicationDetails(Long id, Long candidateId, Long jobId, String motivation,
                                     LocalDate applicationDate) {
        static ApplicationDetails from(Candidature candidature) {
            return new ApplicationDetails(candidature.getId(), candidature.getCandidatId(),
                    candidature.getJobId(), candidature.getMotivation(), candidature.getApplicationDate());
        }
    }
}
