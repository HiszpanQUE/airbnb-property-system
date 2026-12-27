package com.airbnb.config;

import com.airbnb.models.*;
import com.airbnb.repositories.PropertyRepository;
import com.airbnb.repositories.ReservationRepository;
import com.airbnb.repositories.ReviewRepository;
import com.airbnb.repositories.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Profile("dev")
@Component
public class DataSeeder implements CommandLineRunner {
    private final UserRepository userRepository;
    private final PropertyRepository propertyRepository;
    private final ReservationRepository reservationRepository;
    private final ReviewRepository reviewRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, PropertyRepository propertyRepository, ReservationRepository reservationRepository, ReviewRepository reviewRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.propertyRepository = propertyRepository;
        this.reservationRepository = reservationRepository;
        this.reviewRepository = reviewRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0 && propertyRepository.count() == 0) {

            User hostJan = new User();
            hostJan.setName("Jan");
            hostJan.setLastname("Kowalski");
            hostJan.setEmail("jan@example.com");
            hostJan.setPassword(passwordEncoder.encode("haslo123"));
            hostJan.setRole(Role.HOST);

            User hostMarek = new User();
            hostMarek.setName("Marek");
            hostMarek.setLastname("Wiśniewski");
            hostMarek.setEmail("marek@example.com");
            hostMarek.setPassword(passwordEncoder.encode("haslo123"));
            hostMarek.setRole(Role.HOST);

            User guestAnna = new User();
            guestAnna.setName("Anna");
            guestAnna.setLastname("Nowak");
            guestAnna.setEmail("anna@example.com");
            guestAnna.setPassword(passwordEncoder.encode("haslo123"));
            guestAnna.setRole(Role.GUEST);

            User guestPiotr = new User();
            guestPiotr.setName("Piotr");
            guestPiotr.setLastname("Zieliński");
            guestPiotr.setEmail("piotr@example.com");
            guestPiotr.setPassword(passwordEncoder.encode("haslo123"));
            guestPiotr.setRole(Role.GUEST);

            userRepository.saveAll(List.of(hostJan, hostMarek, guestAnna, guestPiotr));

            // Properties
            Property gdanskApartment = new Property();
            gdanskApartment.setName("Sea View Apartment");
            gdanskApartment.setDescription("Modern apartment with a panoramic sea view, 200m from the beach.");
            gdanskApartment.setCity("Gdańsk");
            gdanskApartment.setAddress("ul. Morska 1");
            gdanskApartment.setCountry("Poland");
            gdanskApartment.setPricePerNight(new BigDecimal("450.00"));
            gdanskApartment.setNumberOfRooms(2);
            gdanskApartment.setMaxGuests(4);
            gdanskApartment.setType(PropertyType.APARTMENT);
            gdanskApartment.setOwner(hostJan);

            Property warsawLoft = new Property();
            warsawLoft.setName("Industrial Loft City Center");
            warsawLoft.setDescription("Spacious loft in the heart of Warsaw, close to the metro and Złote Tarasy.");
            warsawLoft.setCity("Warsaw");
            warsawLoft.setAddress("ul. Złota 44");
            warsawLoft.setCountry("Poland");
            warsawLoft.setPricePerNight(new BigDecimal("520.00"));
            warsawLoft.setNumberOfRooms(3);
            warsawLoft.setMaxGuests(5);
            warsawLoft.setType(PropertyType.APARTMENT);
            warsawLoft.setOwner(hostJan);

            Property zakopaneHouse = new Property();
            zakopaneHouse.setName("Mountain Cabin with Giewont View");
            zakopaneHouse.setDescription("Wooden house with a fireplace, terrace, and private parking near hiking trails.");
            zakopaneHouse.setCity("Zakopane");
            zakopaneHouse.setAddress("ul. Kościeliska 28");
            zakopaneHouse.setCountry("Poland");
            zakopaneHouse.setPricePerNight(new BigDecimal("680.00"));
            zakopaneHouse.setNumberOfRooms(4);
            zakopaneHouse.setMaxGuests(8);
            zakopaneHouse.setType(PropertyType.HOUSE);
            zakopaneHouse.setOwner(hostMarek);

            Property krakowStudio = new Property();
            krakowStudio.setName("Cozy Studio Kazimierz");
            krakowStudio.setDescription("Atmospheric apartment for a couple in the heart of Kraków's Kazimierz district.");
            krakowStudio.setCity("Kraków");
            krakowStudio.setAddress("ul. Szeroka 12");
            krakowStudio.setCountry("Poland");
            krakowStudio.setPricePerNight(new BigDecimal("260.00"));
            krakowStudio.setNumberOfRooms(1);
            krakowStudio.setMaxGuests(2);
            krakowStudio.setType(PropertyType.APARTMENT);
            krakowStudio.setOwner(hostMarek);

            Property wroclawVilla = new Property();
            wroclawVilla.setName("Garden Villa Biskupin");
            wroclawVilla.setDescription("Quiet villa in a green neighborhood of Wrocław, ideal for a longer stay.");
            wroclawVilla.setCity("Wrocław");
            wroclawVilla.setAddress("ul. Olszewskiego 15");
            wroclawVilla.setCountry("Poland");
            wroclawVilla.setPricePerNight(new BigDecimal("750.00"));
            wroclawVilla.setNumberOfRooms(5);
            wroclawVilla.setMaxGuests(10);
            wroclawVilla.setType(PropertyType.HOUSE);
            wroclawVilla.setOwner(hostJan);

            propertyRepository.saveAll(List.of(gdanskApartment, warsawLoft, zakopaneHouse, krakowStudio, wroclawVilla));

            // Reservations
            // ID 1: Past, confirmed (already has a review)
            Reservation pastResWithReview = new Reservation();
            pastResWithReview.setProperty(gdanskApartment);
            pastResWithReview.setGuest(guestAnna);
            pastResWithReview.setStartDate(LocalDate.now().minusDays(10));
            pastResWithReview.setEndDate(LocalDate.now().minusDays(7));
            pastResWithReview.setTotalPrice(gdanskApartment.getPricePerNight().multiply(BigDecimal.valueOf(3)));
            pastResWithReview.setStatus(ReservationStatus.CONFIRMED);

            // ID 2: Past, confirmed (NO review yet — ready to test POST /reservations/2/review as Anna)
            Reservation pastResReadyToReview = new Reservation();
            pastResReadyToReview.setProperty(zakopaneHouse);
            pastResReadyToReview.setGuest(guestAnna);
            pastResReadyToReview.setStartDate(LocalDate.now().minusDays(5));
            pastResReadyToReview.setEndDate(LocalDate.now().minusDays(2));
            pastResReadyToReview.setTotalPrice(zakopaneHouse.getPricePerNight().multiply(BigDecimal.valueOf(3)));
            pastResReadyToReview.setStatus(ReservationStatus.CONFIRMED);

            // ID 3: Past, confirmed for Piotr (already has a review)
            Reservation pastPiotrRes = new Reservation();
            pastPiotrRes.setProperty(gdanskApartment);
            pastPiotrRes.setGuest(guestPiotr);
            pastPiotrRes.setStartDate(LocalDate.now().minusDays(20));
            pastPiotrRes.setEndDate(LocalDate.now().minusDays(16));
            pastPiotrRes.setTotalPrice(gdanskApartment.getPricePerNight().multiply(BigDecimal.valueOf(4)));
            pastPiotrRes.setStatus(ReservationStatus.CONFIRMED);

            // ID 4: Upcoming, pending (PENDING — ready to test PATCH /reservations/4/confirm as Jan)
            Reservation upcomingPendingRes = new Reservation();
            upcomingPendingRes.setProperty(warsawLoft);
            upcomingPendingRes.setGuest(guestAnna);
            upcomingPendingRes.setStartDate(LocalDate.now().plusDays(14));
            upcomingPendingRes.setEndDate(LocalDate.now().plusDays(17));
            upcomingPendingRes.setTotalPrice(warsawLoft.getPricePerNight().multiply(BigDecimal.valueOf(3)));
            upcomingPendingRes.setStatus(ReservationStatus.PENDING);

            reservationRepository.saveAll(List.of(pastResWithReview, pastResReadyToReview, pastPiotrRes, upcomingPendingRes));

            // 4. Reviews
            Review review1 = new Review();
            review1.setRating(5);
            review1.setComment("Amazing view from the balcony and great communication with the host. We will definitely be back!");
            review1.setProperty(gdanskApartment);
            review1.setAuthor(guestAnna);
            review1.setReservation(pastResWithReview);

            Review review2 = new Review();
            review2.setRating(4);
            review2.setComment("Very clean and close to the beach. The only downside is paid street parking.");
            review2.setProperty(gdanskApartment);
            review2.setAuthor(guestPiotr);
            review2.setReservation(pastPiotrRes);

            reviewRepository.saveAll(List.of(review1, review2));

            System.out.println("Seed data uploaded to PostgreSQL!");
        }
    }
}