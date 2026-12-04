package ie.dbs.tennisclubsite.member;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.stereotype.Repository;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


// Tells spring this class handles website requests
@Controller
@RequestMapping("/members") // base URL
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    //*** Handles GET requests to /members ***//
    @GetMapping
    public String listMembers(
            @RequestParam(required = false) MemberStatus status,
            Model model) {

        model.addAttribute(
                "members",
                memberService.getMembersByStatus(status)
        );

        model.addAttribute(
                "selectedStatus",
                status == null ? "ALL" : status.name()
        );

        return "member/list";
    }

    //*** Handles GET requests to /members/new ***//
    @GetMapping("/new")
    public String showMemberForm(Model model) {

        model.addAttribute(
                "memberForm",
                new MemberForm()
        );

        return "member/form";
    }

    //*** Handles POST requests to /members ***//
    @PostMapping
    public String createMember(
            @Valid
            @ModelAttribute("memberForm")
            MemberForm memberForm,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return "member/form";
        }

        memberService.createMember(memberForm);

        return "redirect:/members";

    }

    //*** Handles requests to /members/{id}/edit ***//
    @GetMapping("/{id}/edit")
    public String showEditForm(
            @PathVariable Long id,
            Model model) {

        Member member =
                memberService.getMemberById(id);

        if (member == null) {
            return "redirect:/members";
        }

        MemberForm memberForm =
                new MemberForm(
                        member.getMemberName(),
                        member.getMemberEmail(),
                        member.getMemberStatus()
                );

        memberForm.setGender(member.getGender());

        model.addAttribute(
                "memberForm",
                memberForm
        );

        model.addAttribute(
                "memberId",
                id
        );

        return "member/edit";

    }

    //*** Handles POST requests to update a specific member ***//
    @PostMapping("/{id}")
    public String updateMember(
            @PathVariable Long id,
            @Valid
            @ModelAttribute("memberForm")
            MemberForm memberForm,
            BindingResult bindingResult,
            Model model) {

        if (bindingResult.hasErrors()) {

            model.addAttribute("memberId", id);

            return "member/edit";
        }

        Member updatedMember =
                memberService.updateMember(
                        id,
                        memberForm
                );

        if (updatedMember == null) {
            return "redirect:/members";
        }

        return "redirect:/members";
    }

    //*** Handles POST requests to delete a specific member ***//
    @PostMapping("/{id}/delete")
    public String deleteMember(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        boolean deleted = memberService.deleteMember(id);

        if (!deleted) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "This member cannot be deleted because they have existing bookings."
            );

        }
        else {
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Member deleted successfully."
            );
        }

        return "redirect:/members";
    }
}
