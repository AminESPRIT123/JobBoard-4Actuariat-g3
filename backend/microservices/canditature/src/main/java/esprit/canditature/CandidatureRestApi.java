package esprit.canditature;

import esprit.canditature.dto.Candidate;
import esprit.canditature.dto.JobResponse;
import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.feignClient.JobClient;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/mic3/candidature")
public class CandidatureRestApi {

    private final CandidatureRepository repository;
    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    public CandidatureRestApi(
            CandidatureRepository repository,
            CandidatClient candidatClient,
            JobClient jobClient) {
        this.repository = repository;
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }

    @GetMapping("/hello")
    public String sayHello() {
        return "Hello Im microservice 3!";
    }

    @GetMapping("/candidat/{id}")
    public Candidate getCandidat(@PathVariable("id") long id) {
        return candidatClient.findById(id);
    }

    @GetMapping("/job/{id}")
    public JobResponse getJob(@PathVariable("id") Long id) {
        return jobClient.findById(id);
    }

    @GetMapping
    public List<Candidature> lister() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Candidature afficher(@PathVariable("id") Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Candidature introuvable"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Candidature creer(@Valid @RequestBody Creation demande) {
        return repository.save(
                new Candidature(demande.candidatId(), demande.jobId()));
    }

    @PutMapping("/{id}")
    public Candidature modifier(
            @PathVariable("id") Long id,
            @Valid @RequestBody Modification demande) {
        Candidature candidature = afficher(id);
        candidature.modifier(
                demande.candidatId(), demande.jobId(), demande.statut());
        return repository.save(candidature);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable("id") Long id) {
        repository.delete(afficher(id));
    }

    public record Creation(
            @NotNull @Positive Long candidatId,
            @NotNull @Positive Long jobId) {
    }

    public record Modification(
            @NotNull @Positive Long candidatId,
            @NotNull @Positive Long jobId,
            @NotNull Candidature.Statut statut) {
    }
}