package com.example.slotbooking.booking;

import com.example.slotbooking.user.CurrentUser;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api")
public class BookingController {
    private final BookingService service;
    public BookingController(BookingService service) { this.service=service; }
    @PostMapping("/bookings/{slotId}") @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasRole('USER')")
    public BookingDtos.BookingResponse book(@PathVariable Long slotId, @AuthenticationPrincipal CurrentUser user) { return service.book(slotId, user.id()); }
    @GetMapping("/bookings/me") @PreAuthorize("hasRole('USER')")
    public List<BookingDtos.BookingResponse> mine(@AuthenticationPrincipal CurrentUser user) { return service.ownBookings(user.id()); }
    @GetMapping("/manager/bookings") @PreAuthorize("hasRole('MANAGER')")
    public List<BookingDtos.BookingResponse> all() { return service.allBookings(); }
}
