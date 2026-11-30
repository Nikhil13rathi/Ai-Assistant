package com.nikhil.enterpriseai.config;

import com.nikhil.enterpriseai.employee.Employee;
import com.nikhil.enterpriseai.employee.EmployeeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;

@Configuration
public class DemoDataInitializer {
  @Bean CommandLineRunner seedEmployees(EmployeeRepository employees) {
    return args -> {
      if (employees.count()==0) employees.saveAll(List.of(
          new Employee("Aarav Sharma","Engineering","aarav@example.com"),
          new Employee("Meera Iyer","Engineering","meera@example.com"),
          new Employee("Kabir Singh","Finance","kabir@example.com"),
          new Employee("Ananya Rao","Human Resources","ananya@example.com"),
          new Employee("Rohan Verma","Sales","rohan@example.com"),
          new Employee("Diya Nair","Human Resources","diya@example.com")));
    };
  }
}
