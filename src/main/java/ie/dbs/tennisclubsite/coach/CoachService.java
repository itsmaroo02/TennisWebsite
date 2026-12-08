package ie.dbs.tennisclubsite.coach;

import ie.dbs.tennisclubsite.config.CoachNotFoundException;
import ie.dbs.tennisclubsite.court.Court;
import ie.dbs.tennisclubsite.court.CourtRepository;
import ie.dbs.tennisclubsite.booking.Booking;
import ie.dbs.tennisclubsite.booking.BookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class CoachService {

    private final CoachRepository coachRepository;
    private final BookingRepository bookingRepository;

    public CoachService(CoachRepository coachRepository, BookingRepository bookingRepository) {
        this.coachRepository = coachRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional(readOnly = true)
    public List<Coach> getCoaches() {
        return coachRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Coach getCoachById(Long id) {
        return coachRepository
                .findById(id)
                .orElseThrow(() -> new CoachNotFoundException(id));
    }

    //*** Handles the creation of a new coach ***//
    @Transactional
    public Coach createCoach(CoachForm form) {

        Coach coach = new Coach(
                form.getCoachName(),
                form.getCoachEmail()
        );

        return coachRepository.save(coach);

    }

    //*** Handles updating an existing coach ***//
    @Transactional
    public Coach updateCoach(Long id, CoachForm form) {

        Coach coach = coachRepository
                .findById(id)
                .orElseThrow(() -> new CoachNotFoundException(id));

        coach.setCoachName(form.getCoachName());
        coach.setCoachEmail(form.getCoachEmail());

        return coachRepository.save(coach);

    }

    //*** Handles the deletion of a coach ***//
    @Transactional
    public boolean deleteCoach(Long id) {

        Coach coach = coachRepository.findById(id)
                .orElse(null);

        if (coach == null) {
            return false;
        }

        // check whether the coach is attached to any bookings
        if (bookingRepository.existsByCoach(coach)) {
            return false;
        }

        coachRepository.delete(coach);

        return true;
    }

}

