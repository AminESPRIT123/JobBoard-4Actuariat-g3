package esprit.canditature.service;

import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.feignClient.JobClient;
import esprit.canditature.dto.Candidate;
import esprit.canditature.dto.CandidatureRequest;
import esprit.canditature.dto.CandidatureResponse;
import esprit.canditature.dto.JobResponse;
import esprit.canditature.entity.Candidature;
import esprit.canditature.repository.CandidatureRepository;
import esprit.canditature.service.IcandidatureServices;
import org.springframework.stereotype.Service;

@Service
public class CandidatureService implements IcandidatureServices {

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

    @Override
    public CandidatureResponse add(CandidatureRequest request) {

        Candidate candidate = CandidatClient.findById(request.candidateId());
        JobResponse job = jobClient.findById(request.jobId());

        Candidature candidature = new Candidature();
        candidature.setCandidateId(request.candidateId());
        candidature.setJobId(request.jobId());
        candidature.setMotivation(request.motivation());
        candidature.setApplicationDate(request.applicationDate());

        Candidature saved = repository.save(candidature);

        return toResponse(saved, candidate, job);
    }

    private CandidatureResponse toResponse(Candidature c, Candidate candidate, JobResponse job) {
        return new CandidatureResponse(
                c.getId(),
                c.getMotivation(),
                c.getApplicationDate(),
                candidate,
                job
        );
    }
}