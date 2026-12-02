package com.maidbooking.api;

import com.maidbooking.domain.*;
import com.maidbooking.service.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.time.Instant;
import java.math.BigDecimal;
import java.util.*;
@RestController
@RequestMapping("/maids")
public class MaidController {
    private final MaidService service;
    public MaidController(MaidService service) { this.service = service; }
    public record Profile(String name, String locality, Set<String> skills, String gender, double rating, BigDecimal hourlyPrice, List<Slot> availability) {}
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Maid add(@RequestBody Profile p) {
        return service.add(new Maid(UUID.randomUUID(),p.name(),p.locality(),p.skills(),p.gender(),p.rating(),p.hourlyPrice(),p.availability()));
    }
    @GetMapping
    public List<Maid> search(@RequestParam Instant start, @RequestParam Instant end,
        @RequestParam(required=false) String locality, @RequestParam(required=false) String serviceType,
        @RequestParam(required=false) Double minRating, @RequestParam(required=false) BigDecimal maxPrice,
        @RequestParam(required=false) String gender, @RequestParam(required=false) Set<String> skills) {
        return service.search(new SearchCriteria(locality,serviceType,minRating,maxPrice,gender,skills,new Slot(start,end)));
    }
}
