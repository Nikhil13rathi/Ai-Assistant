package com.nikhil.enterpriseai.audit;

import com.nikhil.enterpriseai.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {
    private final AuditEventRepository repository;
    private final CurrentUser currentUser;
    public AuditService(AuditEventRepository repository, CurrentUser currentUser) {
        this.repository=repository; this.currentUser=currentUser;
    }
    @Transactional(propagation=Propagation.REQUIRES_NEW)
    public void record(String action,String resourceType,String resourceId,String outcome,String details) {
        // Never put raw prompts, tokens, secrets, full HR records or retrieved document text here.
        String safeDetails = details == null ? null : details.substring(0,Math.min(details.length(),1800));
        repository.save(new AuditEvent(currentUser.subject(),action,resourceType,resourceId,outcome,safeDetails));
    }
}
