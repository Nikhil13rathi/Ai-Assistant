package com.nikhil.enterpriseai.employee;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface EmployeeRepository extends JpaRepository<Employee,Long> {
  List<Employee> findByDepartmentIgnoreCase(String department, Pageable pageable);
  long countByDepartmentIgnoreCase(String department);
}
