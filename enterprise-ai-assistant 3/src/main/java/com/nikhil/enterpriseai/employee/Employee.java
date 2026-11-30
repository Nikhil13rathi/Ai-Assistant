package com.nikhil.enterpriseai.employee;
import jakarta.persistence.*;
@Entity @Table(name="employees")
public class Employee {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  @Column(nullable=false) private String fullName;
  @Column(nullable=false) private String department;
  @Column(nullable=false, unique=true) private String email;
  protected Employee() {}
  public Employee(String fullName, String department, String email) {
    this.fullName=fullName; this.department=department; this.email=email;
  }
  public Long getId(){return id;} public String getFullName(){return fullName;}
  public String getDepartment(){return department;} public String getEmail(){return email;}
}
