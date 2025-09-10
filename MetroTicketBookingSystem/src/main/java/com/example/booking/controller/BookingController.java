package com.example.booking.controller;

import com.example.booking.model.Booking;
import com.example.booking.repository.BookingRepository;
import com.example.booking.service.FareService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class BookingController {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private FareService fareService;

    // ---------------- Home ----------------
    @GetMapping("/")
    public String homePage() {
        return "index"; // index.html
    }

    // ---------------- Booking List ----------------
    @GetMapping("/bookingList")
    public String viewBookings(Model model) {
        List<Booking> list = bookingRepository.findAll();
        model.addAttribute("listBookings", list);
        return "booking-list"; // booking-list.html
    }

    // ---------------- New Booking Form ----------------
    @GetMapping("/showNewBookingForm")
    public String showNewBookingForm(Model model) {
        Booking booking = new Booking();
        model.addAttribute("booking", booking);
        model.addAttribute("routes", getMetroRoutes()); // station list
        return "booking-form"; // booking-form.html
    }

    // ---------------- Save Booking ----------------
    @PostMapping("/saveBooking")
    public String saveBooking(@ModelAttribute("booking") Booking booking) {
        double fare = fareService.calculateFare(
                booking.getFromLocation(),
                booking.getToLocation()
        );
        booking.setPrice(fare); // backend auto calculation
        bookingRepository.save(booking);
        return "redirect:/bookingList"; // go back to list
    }

    // ---------------- Update Booking ----------------
    @GetMapping("/showFormForUpdate/{id}")
    public String showFormForUpdate(@PathVariable("id") long id, Model model) {
        return bookingRepository.findById(id).map(booking -> {
            model.addAttribute("booking", booking);
            model.addAttribute("routes", getMetroRoutes());
            return "booking-form";
        }).orElseGet(() -> {
            model.addAttribute("errorMessage", "Booking not found with ID: " + id);
            return "error"; // error.html
        });
    }

 // ---------------- Delete Booking ----------------
    @GetMapping("/deleteBooking/{id}")
    public String deleteBooking(@PathVariable("id") long id, Model model) {
        if (bookingRepository.existsById(id)) {
            bookingRepository.deleteById(id);
            return "redirect:/bookingList";
        } else {
            model.addAttribute("errorMessage", "Booking with ID " + id + " not found!");
            return "error"; // Thymeleaf template: error.html
        }
    }


    // ---------------- Helper for Stations ----------------
    private List<String> getMetroRoutes() {
        return List.of(
                "Airport", "Central", "Egmore", "Guindy", "Koyambedu",
                "Vadapalani", "Ashok Nagar", "CMBT", "Anna Nagar",
                "Thirumangalam", "Shenoy Nagar", "Kilpauk", "Nungambakkam",
                "Teynampet", "Saidapet"
        );
    }
}
