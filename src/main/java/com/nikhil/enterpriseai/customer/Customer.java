package com.nikhil.enterpriseai.customer;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity @Table(name="customers")
public class Customer {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  @Column(nullable=false) private String name;
  @Column(nullable=false,unique=true) private String email;
  @Column(nullable=false,precision=14,scale=2) private BigDecimal revenue;
  protected Customer() {}
  public Customer(String name,String email,BigDecimal revenue){this.name=name;this.email=email;this.revenue=revenue;}
  public Long getId(){return id;} public String getName(){return name;}
  public String getEmail(){return email;} public BigDecimal getRevenue(){return revenue;}
}
