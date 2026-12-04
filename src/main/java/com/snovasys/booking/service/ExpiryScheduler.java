package com.snovasys.booking.service;
import org.springframework.scheduling.annotation.Scheduled; import org.springframework.stereotype.Component;
@Component public class ExpiryScheduler {private final BookingService service;public ExpiryScheduler(BookingService s){service=s;}@Scheduled(fixedDelay=10000) public void expire(){service.sweep();}}
