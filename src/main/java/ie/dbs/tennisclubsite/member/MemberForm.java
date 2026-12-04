package ie.dbs.tennisclubsite.member;

import jakarta.validation.constraints.*;

// Holds user info when creating / editing a member

public class MemberForm {

    @NotBlank(message = "Please enter the member's name!")
    private String memberName;

    @NotBlank(message = "Please enter the member's email!")
    @Email(message = "Please enter a valid email address!")
    private String memberEmail;

    private String gender;

    private MemberStatus memberStatus = MemberStatus.ACTIVE;

    public MemberForm() {}

    public MemberForm(String memberName, String memberEmail, MemberStatus memberStatus) {
        this.memberName = memberName;
        this.memberEmail = memberEmail;
        this.memberStatus = memberStatus;
    }

    public String getMemberName() {return memberName;}

    public void setMemberName(String memberName) {this.memberName = memberName;}

    public String getMemberEmail() {return memberEmail;}

    public void setMemberEmail(String memberEmail) {this.memberEmail = memberEmail;}

    public MemberStatus getMemberStatus() { return memberStatus; }

    public void setMemberStatus(MemberStatus memberStatus) { this.memberStatus = memberStatus; }

    public String getGender() { return gender; }

    public void setGender(String gender) { this.gender = gender; }

}
