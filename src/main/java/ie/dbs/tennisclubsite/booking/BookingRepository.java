package ie.dbs.tennisclubsite.booking;

import ie.dbs.tennisclubsite.member.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

//*** Communicates with database and retrieves booking records ***//

public interface BookingRepository
 extends JpaRepository<Booking, Long> {

    List<Booking> findByBookingTypeContainingIgnoreCase(
            String bookingType
    );

    boolean existsByMember(Member member);

    }

