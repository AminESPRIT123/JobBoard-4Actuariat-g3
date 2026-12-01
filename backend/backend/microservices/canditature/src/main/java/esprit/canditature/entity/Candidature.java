package esprit.canditature.entity;

import jakarta.persistence.*;

import java.time.LocalDate;

/// On ne stocke que les identifiants : pas de @ManyToOne, candidat et job vivent dans d'autres bases.
@Entity
public class Candidature {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long candidateId;
    private Long jobId;
    private String motivation;
    private LocalDate applicationDate;

    protected Candidature() {
    }

    public Candidature(Long candidateId, Long jobId, String motivation, LocalDate applicationDate) {
        this.candidateId = candidateId;
        this.jobId = jobId;
        this.motivation = motivation;
        this.applicationDate = applicationDate;
    }

    public Long getId() { return id; }
    public Long getCandidateId() { return candidateId; }
    public Long getJobId() { return jobId; }
    public String getMotivation() { return motivation; }
    public LocalDate getApplicationDate() { return applicationDate; }
}
