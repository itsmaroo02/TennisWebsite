package ie.dbs.tennisclubsite.config;

public class MemberNotFoundException extends RuntimeException {

    public MemberNotFoundException(Long id) {
        super("Member not found with ID: " + id);
    }

}
