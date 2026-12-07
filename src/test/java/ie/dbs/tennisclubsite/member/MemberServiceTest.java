package ie.dbs.tennisclubsite.member;

import ie.dbs.tennisclubsite.booking.BookingRepository;
import ie.dbs.tennisclubsite.coach.Coach;
import ie.dbs.tennisclubsite.coach.CoachRepository;
import ie.dbs.tennisclubsite.config.MemberNotFoundException;
import ie.dbs.tennisclubsite.court.CourtRepository;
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
class MemberServiceTest {

    // Arrange (creating fake repositories (no database connection needed))
    @Mock
    private MemberRepository memberRepository;

    @Mock
    private BookingRepository bookingRepository;

    // MemberService class using the fake repositories
    @InjectMocks
    private MemberService memberService;

    @Test
    void shouldFindMemberById() {

        // Arrange (create member with ID of 3, when repo searches
        // for ID = 3, return member)
        Long memberId = 3L;
        Member member = new Member();

        when(memberRepository.findById(memberId))
                .thenReturn(Optional.of(member));

        // Act (call the getMemberById method in service)
        Member result = memberService.getMemberById(memberId);

        // Assert (Check the returned member to
        // see if it's the one we created)
        assertSame(member, result);

    }

    @Test
    void shouldThrowExceptionWhenMemberNotFound() {

        // Arrange (create member with ID of 99)
        Long memberId = 99L;

        when(memberRepository.findById(memberId))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(MemberNotFoundException.class, () -> {
            memberService.getMemberById(memberId);
        });
    }

    @Test
    void shouldNotDeleteMemberWithBookings() {

        // Arrange (create fake member)
        Long memberId = 3L;

        Member member = new Member();

        when(memberRepository.findById(memberId))
                .thenReturn(Optional.of(member));

        when(bookingRepository.existsByMember(member))
                .thenReturn(true);

        // Act (get result from calling the service method)
        boolean result = memberService.deleteMember(memberId);

        // Assert (check result to make sure it was not deleted)
        assertFalse(result);
    }

    @Test
    void shouldDeleteMemberWithoutBookings() {

        // Arrange (create fake member)
        Long memberId = 4L;

        Member member = new Member();

        when(memberRepository.findById(memberId))
                .thenReturn(Optional.of(member));

        when(bookingRepository.existsByMember(member))
                .thenReturn(false);

        // Act (get result from calling the service method)
        boolean result = memberService.deleteMember(memberId);

        // Assert (check result to make sure member was deleted)
        assertTrue(result);
    }
}
