package esprit.canditature;

import esprit.canditature.dto.Candidate;
import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.feignClient.JobClient;
import feign.Request;
import feign.codec.DecodeException;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"eureka.client.enabled=false", "spring.profiles.active=h2"})
@AutoConfigureMockMvc
class ApplicationsRestApiTests {
    @Autowired
    private MockMvc mvc;

    @MockBean
    private CandidatClient candidatClient;

    @MockBean
    private JobClient jobClient;

    @Test
    void uneReponseJobIllisibleDonne502() throws Exception {
        when(candidatClient.findById(1L)).thenReturn(
                new Candidate(1L, "Badia", "Abouhdid", "badia@example.com", null));
        Request requete = Request.create(Request.HttpMethod.GET,
                "http://JOB/api/jobs/1", Map.of(), null, null, null);
        when(jobClient.findById(1L)).thenThrow(new DecodeException(200, "JSON invalide", requete));

        mvc.perform(post("/mic3/candidature/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"candidateId":1,"jobId":1,"motivation":"Je souhaite postuler."}
                                """))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.detail").value("Réponse du service distant illisible"));
    }
}
