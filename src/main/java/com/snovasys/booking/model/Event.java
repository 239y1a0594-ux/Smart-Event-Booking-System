package com.snovasys.booking.model;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="events")
public class Event {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false) public String name;
 @Column(nullable=false) public Integer capacity;
 @Column(name="remaining_seats",nullable=false) public Integer remainingSeats;
 @Column(name="organiser_id",nullable=false) public Long organiserId;
 @Column(name="created_at",nullable=false) public Instant createdAt=Instant.now();
 protected Event(){} public Event(String n,int c,long o){name=n;capacity=c;remainingSeats=c;organiserId=o;}
}
