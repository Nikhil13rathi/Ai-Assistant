package com.nikhil.enterpriseai.audit;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="audit_events", indexes={
    @Index(name="idx_audit_created_at",columnList="createdAt"),
    @Index(name="idx_audit_actor",columnList="actorSubject")
})
public class AuditEvent {
    @Id private String id=UUID.randomUUID().toString();
    @Column(nullable=false) private String actorSubject;
    @Column(nullable=false) private String action;
    @Column(nullable=false) private String resourceType;
    private String resourceId;
    @Column(nullable=false) private String outcome;
    @Column(length=2000) private String details;
    @Column(nullable=false) private Instant createdAt=Instant.now();
    protected AuditEvent() {}
    public AuditEvent(String actor,String action,String type,String resourceId,String outcome,String details) {
        this.actorSubject=actor; this.action=action; this.resourceType=type;
        this.resourceId=resourceId; this.outcome=outcome; this.details=details;
    }
    public String getId(){return id;} public String getActorSubject(){return actorSubject;}
    public String getAction(){return action;} public String getResourceType(){return resourceType;}
    public String getResourceId(){return resourceId;} public String getOutcome(){return outcome;}
    public String getDetails(){return details;} public Instant getCreatedAt(){return createdAt;}
}
