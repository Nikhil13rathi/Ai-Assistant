
package com.nikhil.enterpriseai.tools;

import com.nikhil.enterpriseai.customer.CustomerRepository;
import com.nikhil.enterpriseai.employee.Employee;
import com.nikhil.enterpriseai.employee.EmployeeRepository;
import com.nikhil.enterpriseai.employee.LeaveBalance;
import com.nikhil.enterpriseai.employee.LeaveBalanceRepository;
import com.nikhil.enterpriseai.security.AuthorizationService;
import com.nikhil.enterpriseai.security.CurrentUser;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class EnterpriseTools {

  private final CustomerRepository customers;
  private final EmployeeRepository employees;
  private final LeaveBalanceRepository leaveBalances;
  private final AuthorizationService authorization;
  private final CurrentUser currentUser;

  public EnterpriseTools(
          CustomerRepository customers,
          EmployeeRepository employees,
          LeaveBalanceRepository leaveBalances,
          AuthorizationService authorization,
          CurrentUser currentUser) {

    this.customers = customers;
    this.employees = employees;
    this.leaveBalances = leaveBalances;
    this.authorization = authorization;
    this.currentUser = currentUser;
  }

  @Tool(description = "Return the five customers with the highest recorded revenue. Requires a sales role.")
  public List<CustomerSummary> getTopCustomers() {
    authorization.requireAnyRole("SALES_ANALYST", "SALES_MANAGER", "AI_ADMIN");

    return customers.findTop5ByOrderByRevenueDesc().stream()
            .map(c -> new CustomerSummary(
                    c.getName(),
                    c.getRevenue().toPlainString()))
            .toList();
  }

  @Tool(description = "Find up to 50 employees in a named department. Requires an HR or manager role.")
  public List<EmployeeSummary> findEmployeesByDepartment(String department, Integer limit) {
    authorization.requireAnyRole("HR_ANALYST", "HR_ADMIN", "MANAGER");

    if (department == null || department.isBlank() || department.length() > 80) {
      throw new IllegalArgumentException("A valid department is required.");
    }

    int safeLimit = limit == null ? 20 : Math.max(1, Math.min(limit, 50));

    return employees.findByDepartmentIgnoreCase(
                    department.trim(),
                    PageRequest.of(0, safeLimit))
            .stream()
            .map(this::toSummary)
            .toList();
  }

  @Tool(description = "Count employees in a named department. Requires an HR or manager role.")
  public long countEmployeesByDepartment(String department) {
    authorization.requireAnyRole("HR_ANALYST", "HR_ADMIN", "MANAGER");

    if (department == null || department.isBlank() || department.length() > 80) {
      throw new IllegalArgumentException("A valid department is required.");
    }

    return employees.countByDepartmentIgnoreCase(department.trim());
  }

  @Tool(description = "Get the authenticated employee's own leave balances, including total, used and remaining days.")
  public List<LeaveBalanceSummary> getMyLeaveBalances() {

    if (currentUser.isDemoUser()) {
      throw new IllegalStateException(
              "Authenticated employee information is unavailable.");
    }

    String email = currentUser.email();

    if (email == null || email.isBlank()) {
      throw new IllegalStateException(
              "Authenticated employee email is unavailable.");
    }

    return leaveBalances.findByEmployee_EmailIgnoreCase(email)
            .stream()
            .map(balance -> new LeaveBalanceSummary(
                    balance.getLeaveType(),
                    balance.getTotalDays(),
                    balance.getUsedDays(),
                    balance.getRemainingDays()))
            .toList();
  }

  private EmployeeSummary toSummary(Employee e) {
    return new EmployeeSummary(
            e.getFullName(),
            e.getDepartment(),
            e.getEmail());
  }

  public record CustomerSummary(String customerName, String totalRevenue) {}

  public record EmployeeSummary(String fullName, String department, String email) {}

  public record LeaveBalanceSummary(
          String leaveType,
          int totalDays,
          int usedDays,
          int remainingDays) {}
}
