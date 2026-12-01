package esprit.canditature;

import esprit.canditature.DTO.Candidate;
import esprit.canditature.DTO.CandidatureRequest;
import esprit.canditature.DTO.CandidatureResponse;
import esprit.canditature.DTO.JobResponse;
import esprit.canditature.FeignClient.CandidatClient;
import esprit.canditature.FeignClient.JobClient;
import esprit.canditature.service.CandidatureService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/mic3/candidature")
public class CandidatureRestApi {

    private final CandidatureService service;
    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    public CandidatureRestApi(CandidatureService service, CandidatClient candidatClient, JobClient jobClient) {
        this.service = service;
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }

    @GetMapping("/hello")
    public String sayHello() {
        return "Hello Im microservice 3!";
    }

    // démonstration : appels Feign directs
    @GetMapping("/candidat/{id}")
    public Candidate getCandidat(@PathVariable("id") Long id) {
        return candidatClient.findById(id);
    }

    @GetMapping("/job/{id}")
    public JobResponse getJob(@PathVariable("id") Long id) {
        return jobClient.findById(id);
    }

    @PostMapping("/applications")
    public CandidatureResponse add(@RequestBody CandidatureRequest request) {
        return service.add(request);
    }
}
