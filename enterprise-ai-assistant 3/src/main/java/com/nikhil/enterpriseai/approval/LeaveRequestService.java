package com.nikhil.enterpriseai.approval;

import com.nikhil.enterpriseai.audit.AuditService;
import com.nikhil.enterpriseai.business.BusinessRulesService;
import com.nikhil.enterpriseai.security.AuthorizationService;
import com.nikhil.enterpriseai.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
public class LeaveRequestService {
    private final LeaveRequestRepository repository;
    private final BusinessRulesService rules;
    private final CurrentUser currentUser;
    private final AuthorizationService authorization;
    private final AuditService audit;
    public LeaveRequestService(LeaveRequestRepository repository, BusinessRulesService rules,
        CurrentUser currentUser, AuthorizationService authorization, AuditService audit) {
        this.repository=repository; this.rules=rules; this.currentUser=currentUser;
        this.authorization=authorization; this.audit=audit;
    }

    @Transactional
    public LeaveRequest submit(LocalDate start, LocalDate end, String reason, String idempotencyKey) {
        rules.validateLeave(start,end,reason);
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            var existing=repository.findByEmployeeSubjectAndIdempotencyKey(currentUser.subject(),idempotencyKey);
            if(existing.isPresent()) return existing.get();
        }
        LeaveRequest saved = repository.save(new LeaveRequest(currentUser.subject(),start,end,reason.trim(),idempotencyKey));
        audit.record("LEAVE_SUBMITTED","LEAVE_REQUEST",saved.getId(),"PENDING",
            "idempotencyKeyPresent=" + (idempotencyKey!=null && !idempotencyKey.isBlank()));
        return saved;
    }

    @Transactional
    public LeaveRequest decide(String id, String decision, String comment) {
        authorization.requireAnyRole("MANAGER","HR_ADMIN");
        LeaveRequest request=repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Leave request not found."));
        request.decide(currentUser.subject(),decision.toUpperCase(),comment);
        audit.record("LEAVE_DECISION","LEAVE_REQUEST",id,request.getStatus(),"decision by authorized approver");
        return request;
    }

    public List<LeaveRequest> mine() { return repository.findByEmployeeSubjectOrderByCreatedAtDesc(currentUser.subject()); }
}
