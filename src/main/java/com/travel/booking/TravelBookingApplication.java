package com.travel.booking;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.List;

/**
 * ==============================================================================================
 * APPLICATION ENTRY POINT & DATABASE SEED RUNNER
 * Path: src/main/java/com/travel/booking/TravelBookingApplication.java
 * ==============================================================================================
 * Seeds default administrator, test user, flight schedules, and luxury hotel listings
 * into MongoDB on initial startup.
 * ==============================================================================================
 */
@SpringBootApplication
public class TravelBookingApplication {

    public static void main(String[] args) {
        SpringApplication.run(TravelBookingApplication.class, args);
    }

    /**
     * Seeds initial travel catalog and default demo accounts into MongoDB on startup
     */
    @Bean
    public CommandLineRunner initDatabase(
            UserRepository userRepository,
            FlightRepository flightRepository,
            HotelRepository hotelRepository,
            BookingRepository bookingRepository,
            PasswordEncoder passwordEncoder) {
        return args -> {
            // 1. Seed Administrator and Demo Customer
            if (!userRepository.existsByEmail("admin@travel.com")) {
                User admin = new User(
                        "System Admin",
                        "admin@travel.com",
                        passwordEncoder.encode("admin123"),
                        "+1-800-555-0199",
                        Role.ROLE_ADMIN
                );
                userRepository.save(admin);
                System.out.println(">>> [INIT] Seeded Default Admin: admin@travel.com / admin123");
            }

            if (!userRepository.existsByEmail("john@travel.com")) {
                User user = new User(
                        "John Doe",
                        "john@travel.com",
                        passwordEncoder.encode("user123"),
                        "+1-555-014-8833",
                        Role.ROLE_USER
                );
                userRepository.save(user);
                System.out.println(">>> [INIT] Seeded Default User: john@travel.com / user123");
            }

            // 2. Seed Flight Routes if empty
            if (flightRepository.count() == 0) {
                List<Flight> flights = Arrays.asList(
                        new Flight("AI-202", "Air India", "New York", "London", "08:30 AM", "08:45 PM", 540.0, 120),
                        new Flight("EK-501", "Emirates", "Dubai", "New York", "10:15 AM", "04:30 PM", 780.0, 85),
                        new Flight("BA-117", "British Airways", "London", "Paris", "01:00 PM", "03:15 PM", 190.0, 60),
                        new Flight("AF-442", "Air France", "Paris", "Tokyo", "11:20 PM", "06:10 PM", 920.0, 45),
                        new Flight("LH-760", "Lufthansa", "Mumbai", "London", "03:40 AM", "08:15 AM", 610.0, 95),
                        new Flight("SQ-402", "Singapore Airlines", "Mumbai", "Dubai", "09:00 AM", "11:15 AM", 320.0, 110)
                );
                flightRepository.saveAll(flights);
                System.out.println(">>> [INIT] Seeded " + flights.size() + " flights into MongoDB");
            }

            // 3. Seed Hotel Accommodations if empty
            if (hotelRepository.count() == 0) {
                List<Hotel> hotels = Arrays.asList(
                        new Hotel("Grand Hyatt Central", "New York", "109 E 42nd St, New York, NY", 4.8, 320.0,
                                Arrays.asList("Deluxe King", "Standard Twin", "Presidential Suite"),
                                Arrays.asList("Free High-Speed WiFi", "Rooftop Pool", "Fitness Center", "Spa & Sauna"),
                                40, "https://images.unsplash.com/photo-1566073771259-6a8506099945?w=600"),
                        new Hotel("The Ritz Luxury Resort", "Paris", "15 Place Vendome, Paris, France", 4.9, 450.0,
                                Arrays.asList("Luxury Suite", "Deluxe Balcony", "Classic French Room"),
                                Arrays.asList("Gourmet Breakfast", "Eiffel Tower View", "Valet Parking", "Spa"),
                                25, "https://images.unsplash.com/photo-1582719508461-905c673771fd?w=600"),
                        new Hotel("Burj Al Arab Oasis", "Dubai", "Jumeirah Beach Rd, Dubai, UAE", 5.0, 680.0,
                                Arrays.asList("Royal Suite", "Executive Panoramic", "Ocean View Suite"),
                                Arrays.asList("Private Beach", "Infinity Pool", "Butler Service", "Helipad"),
                                15, "https://images.unsplash.com/photo-1542314831-068cd1dbfeeb?w=600"),
                        new Hotel("Tokyo Imperial Palace Hotel", "Tokyo", "1-1-1 Marunouchi, Chiyoda, Tokyo", 4.7, 280.0,
                                Arrays.asList("Modern Japanese Room", "Executive Suite", "Standard Single"),
                                Arrays.asList("Authentic Onsen", "Free WiFi", "Michelin Dining", "Subway Direct Access"),
                                35, "https://images.unsplash.com/photo-1503899036084-c55cdd92da26?w=600"),
                        new Hotel("Taj Mahal Palace", "Mumbai", "Apollo Bunder, Colaba, Mumbai", 4.9, 290.0,
                                Arrays.asList("Heritage Suite", "Gateway View Room", "Grand Club"),
                                Arrays.asList("Sea View", "Historic Architecture", "Fine Dining", "Luxury Pool"),
                                50, "https://images.unsplash.com/photo-1571003123894-1f0594d2b5d9?w=600"),
                        new Hotel("The Savoy Riverside", "London", "Strand, London WC2R 0EZ, UK", 4.8, 390.0,
                                Arrays.asList("Thames View Deluxe", "Georgian Suite", "Edwardian Room"),
                                Arrays.asList("River Thames View", "Butler Service", "Afternoon Tea", "Gym"),
                                30, "https://images.unsplash.com/photo-1551882547-ff40c63fe5fa?w=600")
                );
                hotelRepository.saveAll(hotels);
                System.out.println(">>> [INIT] Seeded " + hotels.size() + " hotels into MongoDB");
            }

            // 4. Seed Sample Confirmed Booking
            if (bookingRepository.count() == 0) {
                User demoUser = userRepository.findByEmail("john@travel.com").orElse(null);
                Flight sampleFlight = flightRepository.findAll().stream().findFirst().orElse(null);
                if (demoUser != null && sampleFlight != null) {
                    Booking sampleBooking = new Booking(
                            demoUser.getId(),
                            demoUser.getEmail(),
                            demoUser.getName(),
                            BookingType.FLIGHT,
                            sampleFlight.getId(),
                            sampleFlight.getAirline() + " (" + sampleFlight.getFlightNumber() + ") " + sampleFlight.getOrigin() + " -> " + sampleFlight.getDestination(),
                            "2026-12-25",
                            2,
                            sampleFlight.getPrice() * 2,
                            BookingStatus.CONFIRMED
                    );
                    bookingRepository.save(sampleBooking);
                    System.out.println(">>> [INIT] Seeded sample flight booking for john@travel.com");
                }
            }
        };
    }
}
