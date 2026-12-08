package ie.dbs.tennisclubsite.booking;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

//*************** Stores the booking info returned by the API ***************//

public class BookingApiResponse {

    private Long id;
    private String bookingType;
    private LocalDate date;
    private LocalTime time;
    private int courtNum;
    private String memberName;
    private String matchType;
    private List<String> playerNames;
    private String coachName;

    public BookingApiResponse() {}

    public BookingApiResponse(Long id, String bookingType, LocalDate date, LocalTime time,
                              int courtNum, String memberName, String matchType,
                              List<String> playerNames, String coachName) {
        this.id = id;
        this.bookingType = bookingType;
        this.date = date;
        this.time = time;
        this.courtNum = courtNum;
        this.memberName = memberName;
        this.matchType = matchType;
        this.playerNames = playerNames;
        this.coachName = coachName;
    }

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getBookingType() { return bookingType; }

    public void setBookingType(String bookingType) { this.bookingType = bookingType; }

    public LocalDate getDate() { return date; }

    public void setDate(LocalDate date) { this.date = date; }

    public LocalTime getTime() { return time; }

    public void setTime(LocalTime time) { this.time = time; }

    public int getCourtNum() { return courtNum; }

    public void setCourtNum(int courtNum) { this.courtNum = courtNum; }

    public String getMemberName() { return memberName; }

    public void setMemberName(String memberName) { this.memberName = memberName; }

    public String getMatchType() { return matchType; }

    public void setMatchType(String matchType) { this.matchType = matchType; }

    public List<String> getPlayerNames() { return playerNames; }

    public void setPlayerNames(List<String> playerNames) { this.playerNames = playerNames; }

    public String getCoachName() { return coachName; }

    public void setCoachName(String coachName) { this.coachName = coachName; }
}
