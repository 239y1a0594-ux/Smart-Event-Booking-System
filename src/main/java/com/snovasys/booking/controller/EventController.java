package com.snovasys.booking.controller;
import com.snovasys.booking.dto.Requests;import com.snovasys.booking.service.BookingService;import jakarta.validation.Valid;import org.springframework.security.core.Authentication;import org.springframework.web.bind.annotation.*;import java.util.*;
@RestController @RequestMapping("/api") public class EventController {private final BookingService service;public EventController(BookingService s){service=s;}
 @PostMapping("/events") public Map<String,Object> create(@Valid @RequestBody Requests.CreateEvent r,Authentication a){return service.createEvent(a.getName(),r.name(),r.capacity());}
 @GetMapping("/events") public List<Map<String,Object>> list(){return service.listEvents();}
 @PostMapping("/events/{eventId}/holds") public Map<String,Object> hold(@PathVariable Long eventId,@Valid @RequestBody Requests.CreateHold r,Authentication a){return service.createHold(a.getName(),eventId,r.quantity());}
 @PostMapping("/holds/{holdId}/confirm") public Map<String,Object> confirm(@PathVariable Long holdId,@RequestHeader("Idempotency-Key") String key,Authentication a){return service.confirm(a.getName(),holdId,key);}
 @DeleteMapping("/holds/{holdId}") public Map<String,String> cancelHold(@PathVariable Long holdId,Authentication a){service.cancelHold(a.getName(),holdId);return Map.of("message","Hold cancelled");}
 @DeleteMapping("/bookings/{bookingId}") public Map<String,String> cancelBooking(@PathVariable Long bookingId,Authentication a){service.cancelBooking(a.getName(),bookingId);return Map.of("message","Booking cancelled");}
 @GetMapping("/me/bookings") public Map<String,Object> mine(Authentication a){return service.mine(a.getName());}
}
