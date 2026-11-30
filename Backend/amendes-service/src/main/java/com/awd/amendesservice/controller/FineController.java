package com.awd.amendesservice.controller;

import com.awd.amendesservice.entity.Fine;
import com.awd.amendesservice.entity.Payment;
import com.awd.amendesservice.service.FineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fines")
public class FineController {

    @Autowired
    private FineService fineService;

    // GET /api/fines/user/{userId}
    @GetMapping("/user/{userId}")
    public List<Fine> getFinesByUser(@PathVariable Long userId) {
        return fineService.getFinesByUserId(userId);
    }

    // GET /api/fines/{id}
    @GetMapping("/{id}")
    public Fine getFineById(@PathVariable Long id) {
        return fineService.getFineById(id);
    }

    // POST /api/fines
    @PostMapping
    public Fine createFine(@RequestBody Fine fine) {
        return fineService.createFine(fine);
    }

    // PUT /api/fines/{id}/pay
    @PutMapping("/{id}/pay")
    public Payment payFine(@PathVariable Long id, @RequestBody Payment payment) {
        return fineService.payFine(id, payment);
    }
}