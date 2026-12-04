package com.snovasys.booking.dto;
import jakarta.validation.constraints.*;
public class Requests {
 public record Signup(@NotBlank @Size(max=120) String fullName,@NotBlank @Email String email,@NotBlank @Size(min=8,max=72) String password){}
 public record CreateEvent(@NotBlank @Size(max=180) String name,@Min(1) @Max(100000) int capacity){}
 public record CreateHold(@Min(1) @Max(20) int quantity){}
}
