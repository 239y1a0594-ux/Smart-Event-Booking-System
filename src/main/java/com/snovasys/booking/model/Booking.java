package com.snovasys.booking.model;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="bookings")
public class Booking {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(name="hold_id",nullable=false,unique=true) public Long holdId;
 @Column(name="event_id",nullable=false) public Long eventId;
 @Column(name="user_id",nullable=false) public Long userId;
 @Column(nullable=false) public Integer quantity;
 @Column(nullable=false) public String status="CONFIRMED";
 @Column(name="idempotency_key",nullable=false,unique=true) public String idempotencyKey;
 @Column(name="created_at",nullable=false) public Instant createdAt=Instant.now();
 @Column(name="cancelled_at") public Instant cancelledAt;
 protected Booking(){} public Booking(SeatHold h,String key){holdId=h.id;eventId=h.eventId;userId=h.userId;quantity=h.quantity;idempotencyKey=key;}
}
