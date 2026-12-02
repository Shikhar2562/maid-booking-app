package com.maidbooking.api;

import com.maidbooking.booking.BookingRequest;
import com.maidbooking.domain.Booking;
import com.maidbooking.service.BookingService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.UUID;
@RestController
@RequestMapping("/bookings")
public class BookingController {
    private final BookingService service;
    public BookingController(BookingService service) { this.service = service; }
    public record PaymentRequest(String method) {}
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Booking book(@RequestBody BookingRequest request) { return service.book(request); }
    @GetMapping("/{id}") public Booking get(@PathVariable UUID id) { return service.get(id); }
    @PostMapping("/{id}/occurrences/{occurrenceId}/pay")
    public Booking pay(@PathVariable UUID id, @PathVariable UUID occurrenceId, @RequestBody PaymentRequest request) { return service.pay(id,occurrenceId,request.method()); }
    @PostMapping("/{id}/occurrences/{occurrenceId}/cancel")
    public Booking cancelOccurrence(@PathVariable UUID id, @PathVariable UUID occurrenceId) { return service.cancel(id,occurrenceId); }
    @PostMapping("/{id}/cancel") public Booking cancel(@PathVariable UUID id) { return service.cancel(id,null); }
}
