package com.snovasys.booking.model;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="seat_holds")
public class SeatHold {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(name="event_id",nullable=false) public Long eventId;
 @Column(name="user_id",nullable=false) public Long userId;
 @Column(nullable=false) public Integer quantity;
 @Column(nullable=false) public String status;
 @Column(name="expires_at",nullable=false) public Instant expiresAt;
 @Column(name="created_at",nullable=false) public Instant createdAt=Instant.now();
 protected SeatHold(){} public SeatHold(long e,long u,int q,Instant x){eventId=e;userId=u;quantity=q;expiresAt=x;status="ACTIVE";}
}
