package esprit.canditature;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CandidatureRepository extends JpaRepository<Candidature, Long> {
    boolean existsByCandidatIdAndJobId(Long candidatId, Long jobId);

    @Query("""
            select c from Candidature c
            where (:candidateId is null or c.candidatId = :candidateId)
              and (:jobId is null or c.jobId = :jobId)
            order by c.id
            """)
    List<Candidature> filtrer(@Param("candidateId") Long candidateId, @Param("jobId") Long jobId);
}