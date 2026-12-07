package ie.dbs.tennisclubsite.booking;

import ie.dbs.tennisclubsite.coach.Coach;
import ie.dbs.tennisclubsite.coach.CoachRepository;
import ie.dbs.tennisclubsite.court.CourtRepository;
import ie.dbs.tennisclubsite.member.Member;
import ie.dbs.tennisclubsite.member.MemberRepository;
import static org.mockito.Mockito.verify;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ie.dbs.tennisclubsite.config.BookingNotFoundException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    // Arrange (creating fake repositories (no database connection needed))
    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private CourtRepository courtRepository;

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private CoachRepository coachRepository;

    // BookingService class using the fake repositories
    @InjectMocks
    private BookingService bookingService;

    @Test
    void shouldFindBookingById() {

        // Arrange (create booking with ID of 1, when repo searches
        // for ID = 1, return booking)
        Long bookingId = 1L;
        Booking booking = new Booking();

        when(bookingRepository.findById(bookingId))
                .thenReturn(Optional.of(booking));

        // Act (call the getBookingById method in service)
        Booking result = bookingService.getBookingById(bookingId);

        // Assert (Check the returned booking to
        // see if it's the one we created)
        assertSame(booking, result);

    }

    @Test
    void shouldThrowExceptionWhenBookingNotFound() {

        // Arrange (create booking with ID of 99)
        Long bookingId = 99L;

        when(bookingRepository.findById(bookingId))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(BookingNotFoundException.class, () -> {
            bookingService.getBookingById(bookingId);
        });
    }

    @Test
    void shouldNotDeletePastBooking() {

        // Arrange (create a booking with a date that is past)
        Long bookingId = 1L;

        Booking booking = new Booking();

        booking.setDate(LocalDate.now().minusDays(1));
        booking.setTime(LocalTime.NOON);

        when(bookingRepository.findById(bookingId))
                .thenReturn(Optional.of(booking));

        // Act (try to delete booking)
        boolean result = bookingService.deleteBooking(bookingId);

        // Assert (check if it was refused)
        assertFalse(result);

    }

    @Test
    void shouldDeleteFutureBooking() {

        // Arrange (create a booking with a date in the future)
        Long bookingId = 2L;

        Booking booking = new Booking();

        booking.setDate(LocalDate.now().plusDays(1));
        booking.setTime(LocalTime.NOON);

        when(bookingRepository.findById(bookingId))
                .thenReturn(Optional.of(booking));

        // Act (try to delete the booking)
        boolean result = bookingService.deleteBooking(bookingId);

        // Assert (check if it worked)
        assertTrue(result);
        verify(bookingRepository).delete(booking); // checks if the repo delete method was called with the booking

    }
}
