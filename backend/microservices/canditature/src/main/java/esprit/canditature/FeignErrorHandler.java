package esprit.canditature;

import feign.FeignException;
import feign.RetryableException;
import feign.codec.DecodeException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = {ApplicationsRestApi.class, CandidatureRestApi.class})
public class FeignErrorHandler {
    @ExceptionHandler(FeignException.NotFound.class)
    public ProblemDetail introuvable() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Candidat ou job introuvable");
    }

    @ExceptionHandler(DecodeException.class)
    public ProblemDetail reponseIllisible() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, "Réponse du service distant illisible");
    }

    @ExceptionHandler({RetryableException.class, FeignException.ServiceUnavailable.class})
    public ProblemDetail indisponible() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, "Service distant indisponible");
    }

    @ExceptionHandler(FeignException.class)
    public ProblemDetail erreurDistante(FeignException exception) {
        if (exception.status() == 503) {
            return indisponible();
        }
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, "Erreur du service distant");
    }
}
