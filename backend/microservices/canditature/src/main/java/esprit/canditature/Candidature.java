package esprit.canditature;

import java.time.LocalDate;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(
        name = "uk_candidature_candidate_job", columnNames = {"candidat_id", "job_id"}))
public class Candidature {

    public enum Statut {
        EN_ATTENTE,
        ACCEPTEE,
        REFUSEE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "candidat_id")
    private Long candidatId;

    @Column(name = "job_id")
    private Long jobId;

    @Column(length = 2000)
    private String motivation;

    private LocalDate applicationDate;

    @Enumerated(EnumType.STRING)
    private Statut statut;

    protected Candidature() {
    }

    public Candidature(Long candidatId, Long jobId) {
        this.candidatId = candidatId;
        this.jobId = jobId;
        this.statut = Statut.EN_ATTENTE;
    }

    public void modifier(Long candidatId, Long jobId, Statut statut) {
        this.candidatId = candidatId;
        this.jobId = jobId;
        this.statut = statut;
    }

    public void modifierDetails(String motivation, LocalDate applicationDate) {
        if (motivation != null) {
            this.motivation = motivation;
        }
        if (applicationDate != null) {
            this.applicationDate = applicationDate;
        }
    }

    public String getMotivation() {
        return motivation;
    }

    public LocalDate getApplicationDate() {
        return applicationDate;
    }

    public Long getId() {
        return id;
    }

    public Long getCandidatId() {
        return candidatId;
    }

    public Long getJobId() {
        return jobId;
    }

    public Statut getStatut() {
        return statut;
    }
}