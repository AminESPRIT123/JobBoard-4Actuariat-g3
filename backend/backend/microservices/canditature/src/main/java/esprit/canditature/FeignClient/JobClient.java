package esprit.canditature.FeignClient;

import esprit.canditature.DTO.JobResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** name = nom du service dans Eureka : aucune URL ni port en dur. */
@FeignClient(name = "JOB")
public interface JobClient {

    // chemin exact du contrôleur de job (JobController : @RequestMapping("/api/jobs"))
    @GetMapping("/api/jobs/{id}")
    JobResponse findById(@PathVariable("id") Long id);
}
