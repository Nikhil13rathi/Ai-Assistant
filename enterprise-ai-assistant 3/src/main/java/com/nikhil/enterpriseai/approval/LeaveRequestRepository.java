package com.nikhil.enterpriseai.approval;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest,String> {
    List<LeaveRequest> findByEmployeeSubjectOrderByCreatedAtDesc(String subject);
    Optional<LeaveRequest> findByEmployeeSubjectAndIdempotencyKey(String subject, String key);
}
