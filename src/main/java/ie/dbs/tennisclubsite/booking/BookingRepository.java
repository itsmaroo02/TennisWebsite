package ie.dbs.tennisclubsite.booking;

import ie.dbs.tennisclubsite.member.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import ie.dbs.tennisclubsite.coach.Coach;

//*** Communicates with database and retrieves booking records ***//

public interface BookingRepository
 extends JpaRepository<Booking, Long> {

    List<Booking> findByBookingTypeContainingIgnoreCase(
            String bookingType
    );

    boolean existsByMember(Member member);

    boolean existsByCoach(Coach coach);

    // Find upcoming bookings
    List<Booking> findByDateGreaterThanOrDateEqualsAndTimeGreaterThanEqualOrderByDateAscTimeAsc(
            LocalDate today,
            LocalDate sameDay,
            LocalTime currentTime
    );

    // Find past bookings
    List<Booking> findByDateLessThanOrDateEqualsAndTimeLessThanOrderByDateDescTimeDesc(
            LocalDate today,
            LocalDate sameDay,
            LocalTime currentTime
    );

    // Find all bookings in order by date and time
    List<Booking> findAllByOrderByDateDescTimeDesc();

}

