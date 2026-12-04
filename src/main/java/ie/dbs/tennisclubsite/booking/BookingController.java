package ie.dbs.tennisclubsite.booking;

import ie.dbs.tennisclubsite.court.CourtRepository;
import ie.dbs.tennisclubsite.member.Member;
import ie.dbs.tennisclubsite.member.MemberRepository;
import ie.dbs.tennisclubsite.member.MemberStatus;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Locale;

//*** Handles requests for viewing, creating, editing, and deleting bookings ***//

// HTTP METHODS
// GET --> Get or view information (show all bookings)
// POST --> Send information (create a booking)
// PUT --> Update existing information (update a booking)
// DELETE --> Delete information (delete a booking)

// Tells spring this class handles website requests
@Controller
@RequestMapping("/bookings") // base URL
public class BookingController {

    private final BookingService bookingService;
    private final CourtRepository courtRepository;
    private final MemberRepository memberRepository;

    public BookingController(
            BookingService bookingService,
            CourtRepository courtRepository,
            MemberRepository memberRepository) {

        this.bookingService = bookingService;
        this.courtRepository = courtRepository;
        this.memberRepository = memberRepository;
    }

    //*** Handles GET requests to /bookings ***//
    @GetMapping
    public String listBookings(
            @RequestParam(defaultValue = "UPCOMING") String filter,
            Model model) {

        model.addAttribute(
                "bookings",
                bookingService.getFilteredBookings(filter)
        );

        model.addAttribute(
                "selectedFilter",
                filter.toUpperCase()
        );

        return "booking/list"; // returns booking/list.html
    }

    //*** Handles GET requests to /bookings/new ***//
    @GetMapping("/new")
    public String showBookingForm(Model model) {

        model.addAttribute(
                "bookingForm",
                new BookingForm()
        );

        model.addAttribute(
                "members",
                memberRepository.findByMemberStatusOrderByMemberIDDesc(MemberStatus.ACTIVE)
        );

        model.addAttribute(
                "courts",
                courtRepository.findAll()
        );

        return "booking/form"; // returns booking/form.html
    }

    //*** Handles POST requests to /bookings ***//
    @PostMapping
    public String createBooking(
            @Valid
            @ModelAttribute("bookingForm")
            BookingForm bookingForm,
            BindingResult bindingResult,
            Model model) {

        if (bindingResult.hasErrors()) {

            model.addAttribute(
                    "courts",
                    courtRepository.findAll()
            );

            model.addAttribute(
                    "members",
                    memberRepository.findByMemberStatusOrderByMemberIDDesc(MemberStatus.ACTIVE)
            );

            return "booking/form";
        }

        Booking savedBooking =
                bookingService.createBooking(bookingForm);

        if (savedBooking == null) {

            bindingResult.reject(
                    "booking.invalid",
                    "Booking could not be created, please check your booking details and player requirements."
            );

            model.addAttribute(
                    "courts",
                    courtRepository.findAll()
            );

            model.addAttribute(
                    "members",
                    memberRepository.findByMemberStatusOrderByMemberIDDesc(MemberStatus.ACTIVE)
            );

            return "booking/form";
        }

        return "redirect:/bookings";
    }

    //*** Handles requests to /bookings/{id}/edit ***//
    @GetMapping("/{id}/edit")
    public String showEditForm(
            @PathVariable Long id,
            Model model) {

        Booking booking =
                bookingService.getBookingById(id);

        if (booking == null) {
            return "redirect:/bookings";
        }

        BookingForm bookingForm =
                new BookingForm(
                        booking.getBookingType(),
                        booking.getDate(),
                        booking.getTime(),
                        booking.getCourtID() != null
                                ? booking.getCourtID().getCourtID()
                                : null,
                        booking.getMemberID() != null
                                ? booking.getMemberID().getMemberID()
                                : null
                );

        bookingForm.setMatchType(booking.getMatchType());

        Long bookingMemberId = booking.getMemberID() != null
                ? booking.getMemberID().getMemberID()
                : null;

        bookingForm.setPlayerIds(
                booking.getPlayers().stream()
                        .filter(player -> !player.getMemberID().equals(bookingMemberId))
                        .map(Member::getMemberID)
                        .toList()
        );

        //  ? : --> checks a condition and chooses one of two values

        model.addAttribute(
                "bookingForm",
                bookingForm
        );

        model.addAttribute("bookingId", id);

        model.addAttribute(
                "courts",
                courtRepository.findAll()
        );

        model.addAttribute(
                "members",
                memberRepository.findByMemberStatusOrderByMemberIDDesc(MemberStatus.ACTIVE)
        );

        return "booking/edit"; // opens booking/edit.html
    }

    //*** Handles POST requests to update a specific booking ***//
    @PostMapping("/{id}")
    public String updateBooking(
            @PathVariable Long id,
            @Valid
            @ModelAttribute("bookingForm")
            BookingForm bookingForm,
            BindingResult bindingResult,
            Model model) {

        if (bindingResult.hasErrors()) {

            model.addAttribute("bookingId", id);

            model.addAttribute(
                    "courts",
                    courtRepository.findAll()
            );

            model.addAttribute(
                    "members",
                    memberRepository.findByMemberStatusOrderByMemberIDDesc(MemberStatus.ACTIVE)
            );

            return "booking/edit";
        }

        Booking updatedBooking =
                bookingService.updateBooking(
                        id,
                        bookingForm
                );

        if (updatedBooking == null) {

            bindingResult.reject(
                    "booking.invalid",
                    "Booking could not be updated, please check your booking details and player requirements."
            );

            model.addAttribute("bookingId", id);

            model.addAttribute(
                    "courts",
                    courtRepository.findAll()
            );

            model.addAttribute(
                    "members",
                    memberRepository.findByMemberStatusOrderByMemberIDDesc(MemberStatus.ACTIVE)
            );

            return "booking/edit";
        }

        return "redirect:/bookings";
    }

    //*** Handles POST requests to delete a specific booking ***//
    @PostMapping("/{id}/delete")
    public String deleteBooking(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        boolean deleted = bookingService.deleteBooking(id);

        if (deleted) {
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Booking deleted successfully!"
            );
        }
        else {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Past bookings cannot be deleted."
            );
        }

        return "redirect:/bookings";
    }
}
