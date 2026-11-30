package com.nikhil.enterpriseai.employee;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LeaveBalanceRepository
        extends JpaRepository<LeaveBalance, Long> {

    List<LeaveBalance> findByEmployee_EmailIgnoreCase(String email);
}