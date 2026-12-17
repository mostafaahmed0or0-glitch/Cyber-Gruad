package com.cyberguard.incident;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "incidents")
public class Incident {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String title;
    @Column(nullable=false, length=3000) private String description;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private IncidentType type;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private Severity severity;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private IncidentStatus status;
    private String sourceIp;
    private String affectedAsset;
    @Column(nullable=false) private String createdBy;
    @Column(nullable=false) private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist void onCreate() { createdAt = LocalDateTime.now(); if (status == null) status = IncidentStatus.OPEN; }
    @PreUpdate void onUpdate() { updatedAt = LocalDateTime.now(); }

    public Long getId(){return id;} public String getTitle(){return title;}
    public String getDescription(){return description;} public IncidentType getType(){return type;}
    public Severity getSeverity(){return severity;} public IncidentStatus getStatus(){return status;}
    public String getSourceIp(){return sourceIp;} public String getAffectedAsset(){return affectedAsset;}
    public String getCreatedBy(){return createdBy;} public LocalDateTime getCreatedAt(){return createdAt;}
    public LocalDateTime getUpdatedAt(){return updatedAt;}
    public void setTitle(String v){title=v;} public void setDescription(String v){description=v;}
    public void setType(IncidentType v){type=v;} public void setSeverity(Severity v){severity=v;}
    public void setStatus(IncidentStatus v){status=v;} public void setSourceIp(String v){sourceIp=v;}
    public void setAffectedAsset(String v){affectedAsset=v;} public void setCreatedBy(String v){createdBy=v;}
}
