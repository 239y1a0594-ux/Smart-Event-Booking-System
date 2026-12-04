package com.snovasys.booking.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="app_users")
public class AppUser {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(name="full_name",nullable=false) public String fullName;
 @Column(nullable=false,unique=true) public String email;
 @Column(name="password_hash",nullable=false) public String passwordHash;
 @Column(nullable=false) public String role="USER";
 @Column(name="created_at",nullable=false) public Instant createdAt=Instant.now();
 protected AppUser(){} public AppUser(String n,String e,String p){fullName=n;email=e;passwordHash=p;}
}
