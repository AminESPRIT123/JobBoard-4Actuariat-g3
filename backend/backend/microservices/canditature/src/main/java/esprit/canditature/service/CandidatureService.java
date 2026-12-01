package esprit.canditature.service;

import esprit.canditature.DTO.Candidate;
import esprit.canditature.DTO.CandidatureRequest;
import esprit.canditature.DTO.CandidatureResponse;
import esprit.canditature.DTO.JobResponse;
import esprit.canditature.FeignClient.CandidatClient;
import esprit.canditature.FeignClient.JobClient;
import esprit.canditature.entity.Candidature;
import esprit.canditature.repository.CandidatureRepository;
import org.springframework.stereotype.Service;

@Service
public class CandidatureService {

    private final CandidatureRepository repository;
    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    public CandidatureService(CandidatureRepository repository,
                              CandidatClient candidatClient,
                              JobClient jobClient) {
        this.repository = repository;
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }

    public CandidatureResponse add(CandidatureRequest request) {
        // appels Feign : CANDIDAT puis JOB (via Eureka)
        Candidate candidate = candidatClient.findById(request.candidateId());
        JobResponse job = jobClient.findById(request.jobId());

        Candidature saved = repository.save(new Candidature(
                request.candidateId(), request.jobId(),
                request.motivation(), request.applicationDate()));

        return new CandidatureResponse(saved.getId(), saved.getMotivation(),
                saved.getApplicationDate(), candidate, job);
    }
}
