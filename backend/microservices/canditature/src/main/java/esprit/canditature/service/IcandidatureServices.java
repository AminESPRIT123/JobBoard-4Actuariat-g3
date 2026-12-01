package esprit.canditature.service;
import esprit.canditature.dto.CandidatureRequest;
import esprit.canditature.dto.CandidatureResponse;

public interface IcandidatureServices {
    CandidatureResponse add(CandidatureRequest request);
}