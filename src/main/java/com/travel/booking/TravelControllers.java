package com.travel.booking;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * ==============================================================================================
 * FILE 6 OF 7: REST API CONTROLLERS, BUSINESS SERVICES & DATA TRANSFER OBJECTS (DTOs)
 * Implements endpoints for authentication, flight/hotel search, bookings, and admin panel.
 * ==============================================================================================
 */
public class TravelControllers {
    // Marker class for package packaging
}

// ----------------------------------------------------------------------------------------------
// DATA TRANSFER OBJECTS (DTOs)
// ----------------------------------------------------------------------------------------------

class RegisterRequest {
    private String name;
    private String email;
    private String password;
    private String phone;

    public RegisterRequest() {}
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}

class LoginRequest {
    private String email;
    private String password;

    public LoginRequest() {}
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}

class AuthResponse {
    private String token;
    private String id;
    private String name;
    private String email;
    private String role;

    public AuthResponse(String token, String id, String name, String email, String role) {
        this.token = token;
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
    }

    public String getToken() { return token; }
    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
}

class BookingRequest {
    private BookingType bookingType;
    private String referenceId;
    private String travelDate;
    private Integer quantity;

    public BookingRequest() {}
    public BookingType getBookingType() { return bookingType; }
    public void setBookingType(BookingType bookingType) { this.bookingType = bookingType; }
    public String getReferenceId() { return referenceId; }
    public void setReferenceId(String referenceId) { this.referenceId = referenceId; }
    public String getTravelDate() { return travelDate; }
    public void setTravelDate(String travelDate) { this.travelDate = travelDate; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}

class AdminStatsResponse {
    private long totalUsers;
    private long totalFlights;
    private long totalHotels;
    private long totalBookings;
    private double totalRevenue;

    public AdminStatsResponse(long totalUsers, long totalFlights, long totalHotels, long totalBookings, double totalRevenue) {
        this.totalUsers = totalUsers;
        this.totalFlights = totalFlights;
        this.totalHotels = totalHotels;
        this.totalBookings = totalBookings;
        this.totalRevenue = totalRevenue;
    }

    public long getTotalUsers() { return totalUsers; }
    public long getTotalFlights() { return totalFlights; }
    public long getTotalHotels() { return totalHotels; }
    public long getTotalBookings() { return totalBookings; }
    public double getTotalRevenue() { return totalRevenue; }
}

class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;

    public ApiResponse(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>(true, message, data);
    }

    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null);
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public T getData() { return data; }
}

// ----------------------------------------------------------------------------------------------
// BUSINESS SERVICES
// ----------------------------------------------------------------------------------------------

@Service
class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException("Email is already registered: " + req.getEmail());
        }
        User user = new User(
                req.getName(),
                req.getEmail().toLowerCase().trim(),
                passwordEncoder.encode(req.getPassword()),
                req.getPhone(),
                Role.ROLE_USER
        );
        userRepository.save(user);
        String token = jwtService.generateToken(user.getEmail(), user.getRole().name(), user.getName());
        return new AuthResponse(token, user.getId(), user.getName(), user.getEmail(), user.getRole().name());
    }

    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(req.getEmail().toLowerCase().trim())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        String token = jwtService.generateToken(user.getEmail(), user.getRole().name(), user.getName());
        return new AuthResponse(token, user.getId(), user.getName(), user.getEmail(), user.getRole().name());
    }

    public User getProfile(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
    }
}

@Service
class FlightService {
    private final FlightRepository flightRepository;

    public FlightService(FlightRepository flightRepository) {
        this.flightRepository = flightRepository;
    }

    public List<Flight> getAllFlights() {
        return flightRepository.findAll();
    }

    public List<Flight> searchFlights(String origin, String destination) {
        if ((origin == null || origin.trim().isEmpty()) && (destination == null || destination.trim().isEmpty())) {
            return flightRepository.findAll();
        }
        if (origin != null && !origin.trim().isEmpty() && destination != null && !destination.trim().isEmpty()) {
            return flightRepository.findByOriginIgnoreCaseAndDestinationIgnoreCase(origin.trim(), destination.trim());
        }
        if (origin != null && !origin.trim().isEmpty()) {
            return flightRepository.findByOriginIgnoreCase(origin.trim());
        }
        return flightRepository.findByDestinationIgnoreCase(destination.trim());
    }

    public Flight getFlightById(String id) {
        return flightRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Flight not found with id: " + id));
    }

    public Flight createFlight(Flight flight) {
        return flightRepository.save(flight);
    }

    public Flight updateFlight(String id, Flight flightDetails) {
        Flight flight = getFlightById(id);
        flight.setAirline(flightDetails.getAirline());
        flight.setFlightNumber(flightDetails.getFlightNumber());
        flight.setOrigin(flightDetails.getOrigin());
        flight.setDestination(flightDetails.getDestination());
        flight.setDepartureTime(flightDetails.getDepartureTime());
        flight.setArrivalTime(flightDetails.getArrivalTime());
        flight.setPrice(flightDetails.getPrice());
        flight.setAvailableSeats(flightDetails.getAvailableSeats());
        flight.setStatus(flightDetails.getStatus());
        return flightRepository.save(flight);
    }

    public void deleteFlight(String id) {
        flightRepository.deleteById(id);
    }
}

@Service
class HotelService {
    private final HotelRepository hotelRepository;

    public HotelService(HotelRepository hotelRepository) {
        this.hotelRepository = hotelRepository;
    }

    public List<Hotel> getAllHotels() {
        return hotelRepository.findAll();
    }

    public List<Hotel> searchHotels(String city) {
        if (city == null || city.trim().isEmpty()) {
            return hotelRepository.findAll();
        }
        return hotelRepository.findByCityIgnoreCase(city.trim());
    }

    public Hotel getHotelById(String id) {
        return hotelRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Hotel not found with id: " + id));
    }

    public Hotel createHotel(Hotel hotel) {
        return hotelRepository.save(hotel);
    }

    public Hotel updateHotel(String id, Hotel hotelDetails) {
        Hotel hotel = getHotelById(id);
        hotel.setName(hotelDetails.getName());
        hotel.setCity(hotelDetails.getCity());
        hotel.setAddress(hotelDetails.getAddress());
        hotel.setRating(hotelDetails.getRating());
        hotel.setPricePerNight(hotelDetails.getPricePerNight());
        hotel.setRoomTypes(hotelDetails.getRoomTypes());
        hotel.setAmenities(hotelDetails.getAmenities());
        hotel.setAvailableRooms(hotelDetails.getAvailableRooms());
        hotel.setImageUrl(hotelDetails.getImageUrl());
        return hotelRepository.save(hotel);
    }

    public void deleteHotel(String id) {
        hotelRepository.deleteById(id);
    }
}

@Service
class BookingService {
    private final BookingRepository bookingRepository;
    private final FlightRepository flightRepository;
    private final HotelRepository hotelRepository;
    private final UserRepository userRepository;

    public BookingService(BookingRepository bookingRepository,
                          FlightRepository flightRepository,
                          HotelRepository hotelRepository,
                          UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.flightRepository = flightRepository;
        this.hotelRepository = hotelRepository;
        this.userRepository = userRepository;
    }

    public Booking createBooking(String userEmail, BookingRequest req) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + userEmail));

        int quantity = req.getQuantity() != null && req.getQuantity() > 0 ? req.getQuantity() : 1;
        String details;
        double totalPrice;

        if (req.getBookingType() == BookingType.FLIGHT) {
            Flight flight = flightRepository.findById(req.getReferenceId())
                    .orElseThrow(() -> new NoSuchElementException("Flight not found: " + req.getReferenceId()));
            if (flight.getAvailableSeats() < quantity) {
                throw new IllegalStateException("Not enough seats available. Remaining: " + flight.getAvailableSeats());
            }
            flight.setAvailableSeats(flight.getAvailableSeats() - quantity);
            flightRepository.save(flight);

            details = flight.getAirline() + " (" + flight.getFlightNumber() + ") " +
                    flight.getOrigin() + " to " + flight.getDestination() + " [" + flight.getDepartureTime() + "]";
            totalPrice = flight.getPrice() * quantity;
        } else {
            Hotel hotel = hotelRepository.findById(req.getReferenceId())
                    .orElseThrow(() -> new NoSuchElementException("Hotel not found: " + req.getReferenceId()));
            if (hotel.getAvailableRooms() < quantity) {
                throw new IllegalStateException("Not enough rooms available. Remaining: " + hotel.getAvailableRooms());
            }
            hotel.setAvailableRooms(hotel.getAvailableRooms() - quantity);
            hotelRepository.save(hotel);

            details = hotel.getName() + ", " + hotel.getCity() + " (" + quantity + " room(s))";
            totalPrice = hotel.getPricePerNight() * quantity;
        }

        Booking booking = new Booking(
                user.getId(),
                user.getEmail(),
                user.getName(),
                req.getBookingType(),
                req.getReferenceId(),
                details,
                req.getTravelDate(),
                quantity,
                totalPrice,
                BookingStatus.CONFIRMED
        );

        return bookingRepository.save(booking);
    }

    public List<Booking> getUserBookings(String userEmail) {
        return bookingRepository.findByUserEmailOrderByBookingDateDesc(userEmail);
    }

    public Booking cancelBooking(String bookingId, String userEmail, boolean isAdmin) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NoSuchElementException("Booking not found: " + bookingId));

        if (!isAdmin && !booking.getUserEmail().equalsIgnoreCase(userEmail)) {
            throw new SecurityException("You are not authorized to cancel this booking");
        }

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new IllegalStateException("Booking is already cancelled");
        }

        // Restore seat/room availability
        if (booking.getBookingType() == BookingType.FLIGHT) {
            flightRepository.findById(booking.getReferenceId()).ifPresent(flight -> {
                flight.setAvailableSeats(flight.getAvailableSeats() + booking.getQuantity());
                flightRepository.save(flight);
            });
        } else {
            hotelRepository.findById(booking.getReferenceId()).ifPresent(hotel -> {
                hotel.setAvailableRooms(hotel.getAvailableRooms() + booking.getQuantity());
                hotelRepository.save(hotel);
            });
        }

        booking.setStatus(BookingStatus.CANCELLED);
        return bookingRepository.save(booking);
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAllByOrderByBookingDateDesc();
    }

    public Booking updateStatus(String bookingId, BookingStatus newStatus) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NoSuchElementException("Booking not found: " + bookingId));
        booking.setStatus(newStatus);
        return bookingRepository.save(booking);
    }
}

@Service
class AdminService {
    private final UserRepository userRepository;
    private final FlightRepository flightRepository;
    private final HotelRepository hotelRepository;
    private final BookingRepository bookingRepository;

    public AdminService(UserRepository userRepository,
                        FlightRepository flightRepository,
                        HotelRepository hotelRepository,
                        BookingRepository bookingRepository) {
        this.userRepository = userRepository;
        this.flightRepository = flightRepository;
        this.hotelRepository = hotelRepository;
        this.bookingRepository = bookingRepository;
    }

    public AdminStatsResponse getDashboardStats() {
        long totalUsers = userRepository.count();
        long totalFlights = flightRepository.count();
        long totalHotels = hotelRepository.count();
        List<Booking> bookings = bookingRepository.findAll();
        long totalBookings = bookings.size();

        double totalRevenue = bookings.stream()
                .filter(b -> b.getStatus() != BookingStatus.CANCELLED)
                .mapToDouble(Booking::getTotalPrice)
                .sum();

        return new AdminStatsResponse(totalUsers, totalFlights, totalHotels, totalBookings, totalRevenue);
    }
}

// ----------------------------------------------------------------------------------------------
// REST CONTROLLERS
// ----------------------------------------------------------------------------------------------

@RestController
@RequestMapping("/api/auth")
class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@RequestBody RegisterRequest req) {
        try {
            AuthResponse response = authService.register(req);
            return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Registration successful", response));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@RequestBody LoginRequest req) {
        try {
            AuthResponse response = authService.login(req);
            return ResponseEntity.ok(ApiResponse.ok("Login successful", response));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error("Invalid email or password"));
        }
    }

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<User>> getProfile(Authentication auth) {
        if (auth == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error("Not authenticated"));
        }
        User user = authService.getProfile(auth.getName());
        return ResponseEntity.ok(ApiResponse.ok("User profile fetched", user));
    }
}

@RestController
@RequestMapping("/api/flights")
class FlightController {
    private final FlightService flightService;

    public FlightController(FlightService flightService) {
        this.flightService = flightService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Flight>>> getAllFlights() {
        return ResponseEntity.ok(ApiResponse.ok("Flights retrieved", flightService.getAllFlights()));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Flight>>> searchFlights(
            @RequestParam(required = false) String origin,
            @RequestParam(required = false) String destination) {
        return ResponseEntity.ok(ApiResponse.ok("Search results", flightService.searchFlights(origin, destination)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Flight>> getFlightById(@PathVariable String id) {
        try {
            return ResponseEntity.ok(ApiResponse.ok("Flight found", flightService.getFlightById(id)));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error(e.getMessage()));
        }
    }
}

@RestController
@RequestMapping("/api/hotels")
class HotelController {
    private final HotelService hotelService;

    public HotelController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Hotel>>> getAllHotels() {
        return ResponseEntity.ok(ApiResponse.ok("Hotels retrieved", hotelService.getAllHotels()));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Hotel>>> searchHotels(@RequestParam(required = false) String city) {
        return ResponseEntity.ok(ApiResponse.ok("Search results", hotelService.searchHotels(city)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Hotel>> getHotelById(@PathVariable String id) {
        try {
            return ResponseEntity.ok(ApiResponse.ok("Hotel found", hotelService.getHotelById(id)));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error(e.getMessage()));
        }
    }
}

@RestController
@RequestMapping("/api/bookings")
class BookingController {
    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Booking>> createBooking(Authentication auth, @RequestBody BookingRequest req) {
        try {
            Booking booking = bookingService.createBooking(auth.getName(), req);
            return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Booking confirmed successfully", booking));
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<Booking>>> getMyBookings(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok("User bookings fetched", bookingService.getUserBookings(auth.getName())));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<Booking>> cancelBooking(Authentication auth, @PathVariable String id) {
        try {
            boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().contains("ADMIN"));
            Booking cancelled = bookingService.cancelBooking(id, auth.getName(), isAdmin);
            return ResponseEntity.ok(ApiResponse.ok("Booking cancelled successfully", cancelled));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}

@RestController
@RequestMapping("/api/admin")
class AdminController {
    private final AdminService adminService;
    private final FlightService flightService;
    private final HotelService hotelService;
    private final BookingService bookingService;

    public AdminController(AdminService adminService,
                           FlightService flightService,
                           HotelService hotelService,
                           BookingService bookingService) {
        this.adminService = adminService;
        this.flightService = flightService;
        this.hotelService = hotelService;
        this.bookingService = bookingService;
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<AdminStatsResponse>> getStats() {
        return ResponseEntity.ok(ApiResponse.ok("Dashboard statistics", adminService.getDashboardStats()));
    }

    @PostMapping("/flights")
    public ResponseEntity<ApiResponse<Flight>> addFlight(@RequestBody Flight flight) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Flight added", flightService.createFlight(flight)));
    }

    @PutMapping("/flights/{id}")
    public ResponseEntity<ApiResponse<Flight>> updateFlight(@PathVariable String id, @RequestBody Flight flight) {
        return ResponseEntity.ok(ApiResponse.ok("Flight updated", flightService.updateFlight(id, flight)));
    }

    @DeleteMapping("/flights/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteFlight(@PathVariable String id) {
        flightService.deleteFlight(id);
        return ResponseEntity.ok(ApiResponse.ok("Flight deleted", null));
    }

    @PostMapping("/hotels")
    public ResponseEntity<ApiResponse<Hotel>> addHotel(@RequestBody Hotel hotel) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Hotel added", hotelService.createHotel(hotel)));
    }

    @PutMapping("/hotels/{id}")
    public ResponseEntity<ApiResponse<Hotel>> updateHotel(@PathVariable String id, @RequestBody Hotel hotel) {
        return ResponseEntity.ok(ApiResponse.ok("Hotel updated", hotelService.updateHotel(id, hotel)));
    }

    @DeleteMapping("/hotels/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteHotel(@PathVariable String id) {
        hotelService.deleteHotel(id);
        return ResponseEntity.ok(ApiResponse.ok("Hotel deleted", null));
    }

    @GetMapping("/bookings")
    public ResponseEntity<ApiResponse<List<Booking>>> getAllBookings() {
        return ResponseEntity.ok(ApiResponse.ok("All platform bookings", bookingService.getAllBookings()));
    }

    @PatchMapping("/bookings/{id}/status")
    public ResponseEntity<ApiResponse<Booking>> updateBookingStatus(
            @PathVariable String id,
            @RequestParam BookingStatus status) {
        return ResponseEntity.ok(ApiResponse.ok("Booking status updated", bookingService.updateStatus(id, status)));
    }
}
