package ie.dbs.tennisclubsite.booking;

import ie.dbs.tennisclubsite.config.BookingNotFoundException;
import ie.dbs.tennisclubsite.court.Court;
import ie.dbs.tennisclubsite.court.CourtRepository;
import ie.dbs.tennisclubsite.member.Member;
import ie.dbs.tennisclubsite.member.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ie.dbs.tennisclubsite.coach.Coach;
import ie.dbs.tennisclubsite.coach.CoachRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

//*** Handles booking logic ***//

// LAYERS:
// Controller --> Receives requests from the website or API
// Service --> Decides what needs to happen
// Repository --> Communicates with the database

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final CourtRepository courtRepository;
    private final MemberRepository memberRepository;
    private final CoachRepository coachRepository;

    private static final Logger logger =
            LoggerFactory.getLogger(BookingService.class);

    public BookingService(BookingRepository bookingRepository, CourtRepository courseRepository, MemberRepository memberRepository, CoachRepository coachRepository) {
        this.bookingRepository = bookingRepository;
        this.courtRepository = courseRepository;
        this.memberRepository = memberRepository;
        this.coachRepository = coachRepository;
    }

    @Transactional(readOnly = true)
    public List<Booking> getBookings() {

        logger.debug("Retrieving all Bookings");

        List<Booking> bookings = bookingRepository.findAll();

        logger.info("Retrieved {} Bookings", bookings.size());

        return bookings;
    }

    @Transactional(readOnly = true)
    public Booking getBookingById(Long id) {

        logger.debug("Searching for Booking with ID {}", id);

        return bookingRepository
                .findById(id)
                .orElseThrow(() -> {
                    logger.warn("Booking with ID {} was not found", id);
                    return new BookingNotFoundException(id);
                });
    }

    //*** Get filtered bookings ***//
    @Transactional(readOnly = true)
    public List<Booking> getFilteredBookings(String filter) {

        logger.debug("Retrieving bookings with filter {}", filter);

        LocalDate today = LocalDate.now();
        LocalTime currentTime = LocalTime.now();

        List<Booking> bookings;

        if ("PAST".equalsIgnoreCase(filter)) {
            return bookingRepository
                    .findByDateLessThanOrDateEqualsAndTimeLessThanOrderByDateDescTimeDesc(
                            today, today, currentTime
                    );
        }

        if ("ALL".equalsIgnoreCase(filter)) {
            return bookingRepository.findAllByOrderByDateDescTimeDesc();
        }

        else {
            bookings = bookingRepository
                    .findByDateGreaterThanOrDateEqualsAndTimeGreaterThanEqualOrderByDateAscTimeAsc(
                            today, today, currentTime
                    );
        }

        logger.info("Retrieved {} {} bookings", bookings.size(), filter);

        return bookings;

    }

    //*** Handles the creation of a new booking ***//
    @Transactional
    public Booking createBooking(BookingForm form) {
        Court court = courtRepository
                .findById(form.getCourtId())
                .orElse(null);

        if (court == null) {
            return null;
        }

        Member member = memberRepository
                .findById(form.getMemberId())
                .orElse(null);

        if (member == null) {
            return null;
        }

        Coach coach = null;

        if ("Private Session".equals(form.getBookingType())) {

            if (form.getCoachId() == null) {

                return null;
            }

            coach = coachRepository.
                    findById(form.getCoachId())
                    .orElse(null);

            if (coach == null) {

                return null;
            }
        }

        List<Member> players = new ArrayList<>();

        if (!"Private Session".equals(form.getBookingType())) {
            for (Long playerId : form.getPlayerIds()) {

                Member player = memberRepository.findById(playerId).orElse(null);

                if (player == null) {
                    return null;
                }

                if (!players.contains(player)) {
                    players.add(player);
                }
            }
        }

            if (!players.contains(member)) {
                players.add(member);
            }

            int totalPlayers = players.size();

            if ("Match".equals(form.getBookingType())) {

                if (form.getMatchType() == null || form.getMatchType().isBlank()) {
                    return null;
                }

                if ("Singles".equals(form.getMatchType()) && totalPlayers != 2) {
                    return null;
                }

                if (("Doubles".equals(form.getMatchType()) ||
                        "Mixed Doubles".equals(form.getMatchType())) && totalPlayers != 4) {
                    return null;
                }

                if ("Mixed Doubles".equals(form.getMatchType())) {

                    long malePlayers = players.stream()
                            .filter(player -> "Male".equals(player.getGender()))
                            .count();

                    long femalePlayers = players.stream()
                            .filter(player -> "Female".equals(player.getGender()))
                            .count();


                    if (malePlayers != 2 || femalePlayers != 2) {
                        return null;
                    }
                }
            } else if ("Practice".equals(form.getBookingType())) {

                if (totalPlayers > 4) {
                    return null;
                }
            }

            Booking booking = new Booking(
                    form.getBookingType(), form.getDate(), form.getTime(), court, member
            );

            booking.setMatchType(form.getMatchType());
            booking.setPlayers(players);
            booking.setCoach(coach);

            Booking savedBooking = bookingRepository.save(booking);

            logger.info("Created new Booking with ID {}", savedBooking.getBookingID());

            return savedBooking;

    }

    //*** Handles updating an existing booking ***//
    @Transactional
    public Booking updateBooking(Long id, BookingForm form) {
        Booking booking = bookingRepository.findById(id).orElse(null);

        if (booking == null) {
            return null;
        }

        Court court = courtRepository.findById(form.getCourtId()).orElse(null);

        if (court == null) {
            return null;
        }

        Member member = memberRepository.findById(form.getMemberId()).orElse(null);

        if (member == null) {
            return null;
        }

        Coach coach = null;

        if ("Private Session".equals(form.getBookingType())) {

            if (form.getCoachId() == null) {

                return null;
            }

            coach = coachRepository.
                    findById(form.getCoachId())
                    .orElse(null);

            if (coach == null) {

                return null;
            }
        }

        List<Member> players = new ArrayList<>();

        if (!"Private Session".equals(form.getBookingType())) {
            for (Long playerId : form.getPlayerIds()) {
                Member player = memberRepository.findById(playerId).orElse(null);


                if (player == null) {
                    return null;
                }

                if (!players.contains(player)) {
                    players.add(player);
                }
            }
        }

        if (!players.contains(member)) {
            players.add(member);
        }

        int totalPlayers = players.size();

        if ("Match".equals(form.getBookingType())) {

            if (form.getMatchType() == null || form.getMatchType().isBlank()) {
                return null;
            }

            if ("Singles".equals(form.getMatchType()) && totalPlayers != 2) {
                return null;
            }

            if (("Doubles".equals(form.getMatchType()) ||
                    "Mixed Doubles".equals(form.getMatchType())) && totalPlayers != 4) {
                return null;
            }

            if ("Mixed Doubles".equals(form.getMatchType())) {

                long malePlayers = players.stream()
                        .filter(player -> "Male".equals(player.getGender()))
                        .count();

                long femalePlayers = players.stream()
                        .filter(player -> "Female".equals(player.getGender()))
                        .count();


                if (malePlayers != 2 || femalePlayers != 2) {
                    return null;
                }
            }
        }
        else if ("Practice".equals(form.getBookingType())) {

            if (totalPlayers > 4) {
                return null;
            }
        }

        booking.setBookingType(form.getBookingType());
        booking.setMatchType(form.getMatchType());
        booking.setDate(form.getDate());
        booking.setTime(form.getTime());
        booking.setCourtID(court);
        booking.setMemberID(member);
        booking.setPlayers(players);
        booking.setCoach(coach);

        return bookingRepository.save(booking);
    }

    //*** Handles the deletion of a booking ***//
    @Transactional
    public boolean deleteBooking(Long id) {

        Booking booking = bookingRepository.findById(id).orElse(null);

        if (booking == null) {
            logger.warn("Cannot delete Booking with ID {} because it was not found", id);
            return false;
        }

        LocalDate today = LocalDate.now();
        LocalTime currentTime = LocalTime.now();

        boolean isPast =
                booking.getDate().isBefore(today) ||
                        (booking.getDate().isEqual(today) &&
                                booking.getTime().isBefore(currentTime));

        if (isPast) {
            logger.warn("Cannot delete past Booking with ID {}", id);
            return false;
        }

        bookingRepository.delete(booking);

        logger.info("Deleted Booking with ID {}", id);

        return true;
    }

    // *****************************************
    //               API Section
    // *****************************************

    //*** Gets all bookings and converts them into API responses ***//
    public List<BookingApiResponse> getBookingApiList() {

        List<Booking> bookings =
                bookingRepository.findAll();

        List<BookingApiResponse> responses =
                new ArrayList<>();

        for (Booking booking : bookings) {
            responses.add(toApiResponse(booking));
        }

        return responses;
    }

    //*** Finds one booking and converts it into an API response ***//
    public BookingApiResponse getBookingApiById(Long id) {

        Booking booking =
                bookingRepository.findById(id).orElse(null);

        if (booking == null) {
            return null;
        }

        return toApiResponse(booking);
    }

    //*** Creates a booking using API request details ***//
    public BookingApiResponse createBookingApi(
            BookingApiRequest request) {

        // convert api request into the booking form
        BookingForm form = new BookingForm();

        form.setBookingType(request.getBookingType());
        form.setMatchType(request.getMatchType());
        form.setDate(request.getDate());
        form.setTime(request.getTime());
        form.setCourtId(request.getCourtId());
        form.setMemberId(request.getMemberId());
        form.setPlayerIds(request.getPlayerIds());
        form.setCoachId(request.getCoachId());

        // use existing booking creation rules
        Booking booking = createBooking(form);

        if (booking == null) {
            return null;
        }

        return toApiResponse(booking);
    }

    //*** Handles updating a booking through the API ***//
    public BookingApiResponse updateBookingApi(
            Long id,
            BookingApiRequest request) {

        // convert api request into the booking form
        BookingForm form = new BookingForm();

        form.setBookingType(request.getBookingType());
        form.setMatchType(request.getMatchType());
        form.setDate(request.getDate());
        form.setTime(request.getTime());
        form.setCourtId(request.getCourtId());
        form.setMemberId(request.getMemberId());
        form.setPlayerIds(request.getPlayerIds());
        form.setCoachId(request.getCoachId());

        // use existing booking update rules
        Booking booking = updateBooking(id, form);

        if (booking == null) {
            return null;
        }

        return toApiResponse(booking);
    }

    //*** Converts a booking entity into a BookingAPIResponse ***//
    private BookingApiResponse toApiResponse(
            Booking booking) {

        // Get the names of the players
        List<String> playerNames = booking.getPlayers().stream()
                .map(Member::getMemberName)
                .toList();

        // Get the coaches name
        String coachName = null;

        if (booking.getCoach() != null) {
            coachName = booking.getCoach().getCoachName();
        }

        return new BookingApiResponse(
                booking.getBookingID(),
                booking.getBookingType(),
                booking.getDate(),
                booking.getTime(),
                booking.getCourtID().getCourtNum(),
                booking.getMemberID().getMemberName(),
                booking.getMatchType(),
                playerNames,
                coachName
        );
    }
}
