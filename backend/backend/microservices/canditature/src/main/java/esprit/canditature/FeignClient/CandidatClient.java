package esprit.canditature.FeignClient;

import esprit.canditature.DTO.Candidate;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** name = nom du service dans Eureka : aucune URL ni port en dur. */
@FeignClient(name = "CANDIDAT")
public interface CandidatClient {

    // chemin exact du contrôleur de candidat
    @GetMapping("/mic1/candidates/{id}")
    Candidate findById(@PathVariable("id") Long id);
}
