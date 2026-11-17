package com.nanova.language.meliya.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "media_jobs")
public class MediaJobEntity {
    @Id private UUID id;
    @Enumerated(EnumType.STRING) @Column(name = "job_type", nullable = false) private MediaJobType jobType;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb") private String payload = "{}";
    @Enumerated(EnumType.STRING) @Column(nullable = false) private MediaJobStatus status = MediaJobStatus.QUEUED;
    @Column(nullable = false) private int attempts;
    @Column(name = "error_message") private String errorMessage;
    @Column(name = "created_at", nullable = false) private Instant createdAt = Instant.now();
    @Column(name = "started_at") private Instant startedAt;
    @Column(name = "completed_at") private Instant completedAt;

    protected MediaJobEntity() {}
    public MediaJobEntity(MediaJobType jobType, String payload) { this.id = UUID.randomUUID(); this.jobType = jobType; this.payload = payload; }
    public UUID getId() { return id; }
    public MediaJobType getJobType() { return jobType; }
    public String getPayload() { return payload; }
    public MediaJobStatus getStatus() { return status; }
    public void claim() { status = MediaJobStatus.RUNNING; attempts++; startedAt = Instant.now(); }
    public void complete() { status = MediaJobStatus.DONE; completedAt = Instant.now(); errorMessage = null; }
    public void fail(String message) { status = MediaJobStatus.FAILED; completedAt = Instant.now(); errorMessage = message; }
}
