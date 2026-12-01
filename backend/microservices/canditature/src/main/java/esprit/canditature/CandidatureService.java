package esprit.canditature;

import esprit.canditature.dto.CandidateurResponce;
import esprit.canditature.dto.CandidatureRequest;
import esprit.canditature.dto.Candidate;
import esprit.canditature.dto.JobResponse;
import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.feignClient.JobClient;
import java.time.LocalDate;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CandidatureService {
    private final CandidatureRepository repository;
    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    public CandidatureService(CandidatureRepository repository, CandidatClient candidatClient,
                              JobClient jobClient) {
        this.repository = repository;
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }

    public List<Candidature> lister(Long candidateId, Long jobId) {
        return repository.filtrer(candidateId, jobId);
    }

    public CandidateurResponce afficher(Long id) {
        Candidature candidature = trouver(id);
        Candidate candidat = candidatClient.findById(candidature.getCandidatId());
        JobResponse job = jobClient.findById(candidature.getJobId());
        return new CandidateurResponce(id, candidature.getMotivation(),
                candidature.getApplicationDate(), candidat, job);
    }

    public Candidature creer(CandidatureRequest demande) {
        candidatClient.findById(demande.candidateId());
        JobResponse job = jobClient.findById(demande.jobId());
        if (job == null || job.available() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Réponse du service JOB incomplète");
        }
        if (!job.available()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Le job est fermé");
        }
        if (repository.existsByCandidatIdAndJobId(demande.candidateId(), demande.jobId())) {
            throw doublon();
        }
        Candidature candidature = new Candidature(demande.candidateId(), demande.jobId());
        LocalDate date = demande.applicationDate() == null ? LocalDate.now() : demande.applicationDate();
        candidature.modifierDetails(demande.motivation(), date);
        try {
            return repository.saveAndFlush(candidature);
        } catch (DataIntegrityViolationException exception) {
            if (repository.existsByCandidatIdAndJobId(demande.candidateId(), demande.jobId())) {
                throw doublon();
            }
            throw exception;
        }
    }

    @Transactional
    public Candidature modifier(Long id, String motivation, LocalDate date) {
        Candidature candidature = trouver(id);
        candidature.modifierDetails(motivation, date);
        return candidature;
    }

    @Transactional
    public void supprimer(Long id) {
        repository.delete(trouver(id));
    }

    private Candidature trouver(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidature introuvable"));
    }

    private ResponseStatusException doublon() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Une candidature existe déjà pour ce candidat et ce job");
    }
}
