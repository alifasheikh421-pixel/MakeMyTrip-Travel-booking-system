package com.travel.booking;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * ==============================================================================================
 * FILE 5 OF 7: DOMAIN ENTITIES & MONGODB REPOSITORIES
 * Contains all data models (User, Flight, Hotel, Booking) and Spring Data Mongo repositories.
 * ==============================================================================================
 */
public class TravelModels {
    // Marker class for package packaging
}

// ----------------------------------------------------------------------------------------------
// ENUMS
// ----------------------------------------------------------------------------------------------

enum Role {
    ROLE_USER,
    ROLE_ADMIN
}

enum BookingType {
    FLIGHT,
    HOTEL
}

enum BookingStatus {
    CONFIRMED,
    CANCELLED,
    COMPLETED
}

// ----------------------------------------------------------------------------------------------
// ENTITIES / DOCUMENTS
// ----------------------------------------------------------------------------------------------

@Document(collection = "users")
class User {
    @Id
    private String id;
    private String name;
    @Indexed(unique = true)
    private String email;
    private String password;
    private String phone;
    private Role role = Role.ROLE_USER;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt = LocalDateTime.now();

    public User() {}

    public User(String name, String email, String password, String phone, Role role) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.role = role != null ? role : Role.ROLE_USER;
        this.createdAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

@Document(collection = "flights")
class Flight {
    @Id
    private String id;
    @Indexed(unique = true)
    private String flightNumber;
    private String airline;
    private String origin;
    private String destination;
    private String departureTime;
    private String arrivalTime;
    private Double price;
    private Integer availableSeats;
    private String status = "SCHEDULED";

    public Flight() {}

    public Flight(String flightNumber, String airline, String origin, String destination,
                  String departureTime, String arrivalTime, Double price, Integer availableSeats) {
        this.flightNumber = flightNumber;
        this.airline = airline;
        this.origin = origin;
        this.destination = destination;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.price = price;
        this.availableSeats = availableSeats;
        this.status = "SCHEDULED";
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getFlightNumber() { return flightNumber; }
    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }
    public String getAirline() { return airline; }
    public void setAirline(String airline) { this.airline = airline; }
    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public String getDepartureTime() { return departureTime; }
    public void setDepartureTime(String departureTime) { this.departureTime = departureTime; }
    public String getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(String arrivalTime) { this.arrivalTime = arrivalTime; }
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
    public Integer getAvailableSeats() { return availableSeats; }
    public void setAvailableSeats(Integer availableSeats) { this.availableSeats = availableSeats; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

@Document(collection = "hotels")
class Hotel {
    @Id
    private String id;
    private String name;
    private String city;
    private String address;
    private Double rating;
    private Double pricePerNight;
    private List<String> roomTypes = new ArrayList<>();
    private List<String> amenities = new ArrayList<>();
    private Integer availableRooms;
    private String imageUrl;

    public Hotel() {}

    public Hotel(String name, String city, String address, Double rating, Double pricePerNight,
                 List<String> roomTypes, List<String> amenities, Integer availableRooms, String imageUrl) {
        this.name = name;
        this.city = city;
        this.address = address;
        this.rating = rating;
        this.pricePerNight = pricePerNight;
        this.roomTypes = roomTypes;
        this.amenities = amenities;
        this.availableRooms = availableRooms;
        this.imageUrl = imageUrl;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }
    public Double getPricePerNight() { return pricePerNight; }
    public void setPricePerNight(Double pricePerNight) { this.pricePerNight = pricePerNight; }
    public List<String> getRoomTypes() { return roomTypes; }
    public void setRoomTypes(List<String> roomTypes) { this.roomTypes = roomTypes; }
    public List<String> getAmenities() { return amenities; }
    public void setAmenities(List<String> amenities) { this.amenities = amenities; }
    public Integer getAvailableRooms() { return availableRooms; }
    public void setAvailableRooms(Integer availableRooms) { this.availableRooms = availableRooms; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}

@Document(collection = "bookings")
class Booking {
    @Id
    private String id;
    private String userId;
    private String userEmail;
    private String userName;
    private BookingType bookingType;
    private String referenceId; // Flight ID or Hotel ID
    private String details;     // Flight or Hotel summary
    private String travelDate;  // Departure date or check-in date
    private Integer quantity;   // Passengers count or rooms count
    private Double totalPrice;
    private BookingStatus status = BookingStatus.CONFIRMED;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime bookingDate = LocalDateTime.now();

    public Booking() {}

    public Booking(String userId, String userEmail, String userName, BookingType bookingType,
                   String referenceId, String details, String travelDate, Integer quantity,
                   Double totalPrice, BookingStatus status) {
        this.userId = userId;
        this.userEmail = userEmail;
        this.userName = userName;
        this.bookingType = bookingType;
        this.referenceId = referenceId;
        this.details = details;
        this.travelDate = travelDate;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
        this.status = status != null ? status : BookingStatus.CONFIRMED;
        this.bookingDate = LocalDateTime.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public BookingType getBookingType() { return bookingType; }
    public void setBookingType(BookingType bookingType) { this.bookingType = bookingType; }
    public String getReferenceId() { return referenceId; }
    public void setReferenceId(String referenceId) { this.referenceId = referenceId; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
    public String getTravelDate() { return travelDate; }
    public void setTravelDate(String travelDate) { this.travelDate = travelDate; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public Double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(Double totalPrice) { this.totalPrice = totalPrice; }
    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }
    public LocalDateTime getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDateTime bookingDate) { this.bookingDate = bookingDate; }
}

// ----------------------------------------------------------------------------------------------
// REPOSITORIES
// ----------------------------------------------------------------------------------------------

@Repository
interface UserRepository extends MongoRepository<User, String> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}

@Repository
interface FlightRepository extends MongoRepository<Flight, String> {
    List<Flight> findByOriginIgnoreCaseAndDestinationIgnoreCase(String origin, String destination);
    List<Flight> findByOriginIgnoreCase(String origin);
    List<Flight> findByDestinationIgnoreCase(String destination);
}

@Repository
interface HotelRepository extends MongoRepository<Hotel, String> {
    List<Hotel> findByCityIgnoreCase(String city);
}

@Repository
interface BookingRepository extends MongoRepository<Booking, String> {
    List<Booking> findByUserIdOrderByBookingDateDesc(String userId);
    List<Booking> findByUserEmailOrderByBookingDateDesc(String userEmail);
    List<Booking> findAllByOrderByBookingDateDesc();
}
