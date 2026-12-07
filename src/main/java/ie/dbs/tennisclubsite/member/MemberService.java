package ie.dbs.tennisclubsite.member;

import ie.dbs.tennisclubsite.booking.BookingRepository;
import ie.dbs.tennisclubsite.config.MemberNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class MemberService {

    private final MemberRepository memberRepository;
    private final BookingRepository bookingRepository;

    public MemberService(
            MemberRepository memberRepository,
            BookingRepository bookingRepository)
    {
        this.memberRepository = memberRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional(readOnly = true)
    public List<Member> getMembers() {
        return memberRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Member getMemberById(Long id) {
        return memberRepository
                .findById(id)
                .orElseThrow(() -> new MemberNotFoundException(id));
    }

    //*** Get members filtered by status ***//
    @Transactional(readOnly = true)
    public List<Member> getMembersByStatus(MemberStatus status) {
        if (status == null) {
            return memberRepository.findAllByOrderByMemberIDDesc();
        }

        return memberRepository.findByMemberStatusOrderByMemberIDDesc(status);

    }

    //*** Handles the creation of a new member ***//
    @Transactional
    public Member createMember(MemberForm form) {

        Member member = new Member(
                form.getMemberName(),
                form.getMemberEmail()
        );

        member.setGender(form.getGender());

        return memberRepository.save(member);

    }

    //*** Handles updating an existing member ***//
    @Transactional
    public Member updateMember(Long id, MemberForm form) {

        Member member = memberRepository
                .findById(id)
                .orElseThrow(() -> new MemberNotFoundException(id));

        member.setMemberName(form.getMemberName());
        member.setMemberEmail(form.getMemberEmail());
        member.setMemberStatus(form.getMemberStatus());
        member.setGender(form.getGender());

        return memberRepository.save(member);

    }

    //*** Handles the deletion of a member ***//
    @Transactional
    public boolean deleteMember(Long id) {

        Member member = memberRepository
                .findById(id)
                .orElse(null);

        if (member == null) {
            return false;
        }

        if (bookingRepository.existsByMember(member)) {
            return false;
        }

        memberRepository.delete(member);

        return true;
    }

}

