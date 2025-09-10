package com.example.booking.service;

import org.springframework.stereotype.Service;

@Service
public class FareService {

    // Flat fare logic
    public double calculateFare(String from, String to) {
        if (from != null && to != null && !from.equals(to)) {
            return 10.0; // Flat fare if stations are different
        }
        return 0.0; // If same station or not selected
    }
}
