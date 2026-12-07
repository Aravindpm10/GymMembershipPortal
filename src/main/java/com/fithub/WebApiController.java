package com.fithub;

import java.sql.Date;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class WebApiController {
    private static final Pattern PHONE_PATTERN = Pattern.compile("\\d{10}");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    private final JdbcTemplate jdbcTemplate;
    private final UserAuthentication userAuthentication;

    public WebApiController(JdbcTemplate jdbcTemplate, UserAuthentication userAuthentication) {
        this.jdbcTemplate = jdbcTemplate;
        this.userAuthentication = userAuthentication;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        if (blank(request.username()) || blank(request.password())) {
            return error("Please enter both username and password.", HttpStatus.BAD_REQUEST);
        }
        Optional<Map<String, Object>> authenticatedUser = userAuthentication.authenticate(
            request.username().trim(), request.password());
        return authenticatedUser.<ResponseEntity<?>>map(ResponseEntity::ok)
            .orElseGet(() -> error("Invalid username or password.", HttpStatus.UNAUTHORIZED));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegistrationRequest request) {
        if (blank(request.name()) || blank(request.gender()) || blank(request.dob())
                || blank(request.phone()) || blank(request.email()) || blank(request.password())
                || blank(request.username()) || "Select gender".equals(request.gender())) {
            return error("Please complete every field.", HttpStatus.BAD_REQUEST);
        }
        if (!PHONE_PATTERN.matcher(request.phone().trim()).matches()) {
            return error("Phone number must contain exactly 10 digits.", HttpStatus.BAD_REQUEST);
        }
        if (!EMAIL_PATTERN.matcher(request.email().trim()).matches()) {
            return error("Please enter a valid email address.", HttpStatus.BAD_REQUEST);
        }
        if (request.password().length() < 5) {
            return error("Password must contain at least 5 characters.", HttpStatus.BAD_REQUEST);
        }
        try {
            Date dateOfBirth = Date.valueOf(request.dob());
            if (usernameExists(request.username(), null)) {
                return error("That username already exists. Please choose another.", HttpStatus.CONFLICT);
            }
            jdbcTemplate.update("INSERT INTO Members (Name, Gender, DOB, Phone, Email, Password, Status, Username) "
                            + "VALUES (?, ?, ?, ?, ?, ?, 'Active', ?)",
                    request.name().trim(), request.gender(), dateOfBirth, request.phone().trim(),
                    request.email().trim(), request.password(), request.username().trim());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("message", "Registration successful. Your FitHub account is now active."));
        } catch (IllegalArgumentException exception) {
            return error("Please enter a valid date of birth.", HttpStatus.BAD_REQUEST);
        } catch (DuplicateKeyException exception) {
            return error("That username already exists. Please choose another.", HttpStatus.CONFLICT);
        }
    }

    @GetMapping("/members/ids")
    public List<Integer> memberIds() {
        return jdbcTemplate.queryForList("SELECT MemberID FROM Members ORDER BY MemberID", Integer.class);
    }

    @GetMapping("/members/by-username/{username}")
    public ResponseEntity<?> memberByUsername(@PathVariable String username) {
        List<Integer> memberIds = jdbcTemplate.queryForList(
                "SELECT MemberID FROM Members WHERE Username = ? AND Status = 'Active'",
                Integer.class, username);
        return memberIds.isEmpty()
                ? error("The logged-in member could not be found.", HttpStatus.NOT_FOUND)
                : ResponseEntity.ok(Map.of("memberId", memberIds.get(0)));
    }

    @GetMapping("/members/{memberId}")
    public ResponseEntity<?> getMember(@PathVariable int memberId) {
        List<Member> members = jdbcTemplate.query(
                "SELECT MemberID, Name, Gender, DOB, Phone, Email, Password, Status, Username "
                        + "FROM Members WHERE MemberID = ?",
                (result, rowNumber) -> new Member(
                        result.getInt("MemberID"), result.getString("Name"), result.getString("Gender"),
                        result.getDate("DOB").toLocalDate().toString(), result.getString("Phone"),
                        result.getString("Email"), result.getString("Password"), result.getString("Status"),
                        result.getString("Username")), memberId);
        return members.isEmpty()
                ? error("Member not found.", HttpStatus.NOT_FOUND)
                : ResponseEntity.ok(members.get(0));
    }

    @GetMapping("/members/{memberId}/memberships")
    public ResponseEntity<?> memberMembershipHistory(@PathVariable int memberId) {
        List<MembershipDetails> memberships = jdbcTemplate.query(
                membershipDetailsQuery(" WHERE ms.MemberID = ?"), this::mapMembershipDetails, memberId);
        return ResponseEntity.ok(memberships);
    }

    @PostMapping("/members")
    public ResponseEntity<?> addMember(@RequestBody Member member) {
        String validationError = validateMember(member);
        if (validationError != null) {
            return error(validationError, HttpStatus.BAD_REQUEST);
        }
        if (memberExists(member.memberId())) {
            return error("That Member ID already exists. Use Update for an existing member.", HttpStatus.CONFLICT);
        }
        if (usernameExists(member.username(), null)) {
            return error("That username already exists. Please choose another.", HttpStatus.CONFLICT);
        }
        try {
            jdbcTemplate.update("INSERT INTO Members "
                            + "(MemberID, Name, Gender, DOB, Phone, Email, Password, Status, Username) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    member.memberId(), member.name().trim(), member.gender(), Date.valueOf(member.dob()),
                    member.phone().trim(), member.email().trim(), member.password(), member.status(),
                    member.username().trim());
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Member added successfully."));
        } catch (DuplicateKeyException exception) {
            return error("That member or username already exists.", HttpStatus.CONFLICT);
        }
    }

    @PutMapping("/members/{memberId}")
    public ResponseEntity<?> updateMember(@PathVariable int memberId, @RequestBody Member member) {
        String validationError = validateMember(member);
        if (validationError != null) {
            return error(validationError, HttpStatus.BAD_REQUEST);
        }
        if (!memberExists(memberId)) {
            return error("Select an existing Member ID before updating.", HttpStatus.NOT_FOUND);
        }
        if (usernameExists(member.username(), memberId)) {
            return error("That username is already used by another member.", HttpStatus.CONFLICT);
        }
        jdbcTemplate.update("UPDATE Members SET Name = ?, Gender = ?, DOB = ?, Phone = ?, Email = ?, "
                        + "Password = ?, Status = ?, Username = ? WHERE MemberID = ?",
                member.name().trim(), member.gender(), Date.valueOf(member.dob()), member.phone().trim(),
                member.email().trim(), member.password(), member.status(), member.username().trim(), memberId);
        return ResponseEntity.ok(Map.of("message", "Member details updated successfully."));
    }

    @DeleteMapping("/members/{memberId}")
    public ResponseEntity<?> deleteMember(@PathVariable int memberId) {
        int deleted = jdbcTemplate.update("DELETE FROM Members WHERE MemberID = ?", memberId);
        return deleted == 0
                ? error("That member no longer exists.", HttpStatus.NOT_FOUND)
                : ResponseEntity.ok(Map.of("message", "Member deleted successfully."));
    }

    @GetMapping("/trainers/ids")
    public List<Integer> trainerIds() {
        return jdbcTemplate.queryForList("SELECT TrainerID FROM Trainers ORDER BY TrainerID", Integer.class);
    }

    @GetMapping("/trainers/{trainerId}")
    public ResponseEntity<?> getTrainer(@PathVariable int trainerId) {
        List<Trainer> trainers = jdbcTemplate.query(
                "SELECT TrainerID, Name, Gender, Phone, Email, Specialization, Salary, Password, Status "
                        + "FROM Trainers WHERE TrainerID = ?",
                (result, rowNumber) -> new Trainer(
                        result.getInt("TrainerID"), result.getString("Name"), result.getString("Gender"),
                        result.getString("Phone"), result.getString("Email"),
                        result.getString("Specialization"), result.getBigDecimal("Salary"),
                        result.getString("Password"), result.getString("Status")), trainerId);
        return trainers.isEmpty()
                ? error("Trainer not found.", HttpStatus.NOT_FOUND)
                : ResponseEntity.ok(trainers.get(0));
    }

    @PostMapping("/trainers")
    public ResponseEntity<?> addTrainer(@RequestBody Trainer trainer) {
        String validationError = validateTrainer(trainer);
        if (validationError != null) {
            return error(validationError, HttpStatus.BAD_REQUEST);
        }
        try {
            jdbcTemplate.update("INSERT INTO Trainers "
                            + "(Name, Gender, Phone, Email, Specialization, Salary, Password, Status) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                    trainer.name().trim(), trainer.gender(), trainer.phone().trim(), trainer.email().trim(),
                    trainer.specialization().trim(), trainer.salary(), trainer.password(), trainer.status());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("message", "Trainer added successfully."));
        } catch (DuplicateKeyException exception) {
            return error("That phone number or email already exists.", HttpStatus.CONFLICT);
        }
    }

    @PutMapping("/trainers/{trainerId}")
    public ResponseEntity<?> updateTrainer(@PathVariable int trainerId, @RequestBody Trainer trainer) {
        String validationError = validateTrainer(trainer);
        if (validationError != null) {
            return error(validationError, HttpStatus.BAD_REQUEST);
        }
        if (!trainerExists(trainerId)) {
            return error("Select an existing Trainer ID before updating.", HttpStatus.NOT_FOUND);
        }
        try {
            jdbcTemplate.update("UPDATE Trainers SET Name = ?, Gender = ?, Phone = ?, Email = ?, "
                            + "Specialization = ?, Salary = ?, Password = ?, Status = ? WHERE TrainerID = ?",
                    trainer.name().trim(), trainer.gender(), trainer.phone().trim(), trainer.email().trim(),
                    trainer.specialization().trim(), trainer.salary(), trainer.password(), trainer.status(), trainerId);
            return ResponseEntity.ok(Map.of("message", "Trainer details updated successfully."));
        } catch (DuplicateKeyException exception) {
            return error("That phone number or email already exists.", HttpStatus.CONFLICT);
        }
    }

    @DeleteMapping("/trainers/{trainerId}")
    public ResponseEntity<?> deleteTrainer(@PathVariable int trainerId) {
        int deleted = jdbcTemplate.update("DELETE FROM Trainers WHERE TrainerID = ?", trainerId);
        return deleted == 0
                ? error("That trainer no longer exists.", HttpStatus.NOT_FOUND)
                : ResponseEntity.ok(Map.of("message", "Trainer deleted successfully."));
    }

    @GetMapping("/management/memberships")
    public List<MembershipDetails> managementMemberships() {
        return jdbcTemplate.query(membershipDetailsQuery(""), this::mapMembershipDetails);
    }

    @GetMapping("/management/memberships/{membershipId}")
    public ResponseEntity<?> getManagementMembership(@PathVariable int membershipId) {
        List<MembershipDetails> memberships = jdbcTemplate.query(
                membershipDetailsQuery(" WHERE ms.MembershipID = ?"), this::mapMembershipDetails, membershipId);
        return memberships.isEmpty()
                ? error("Membership not found.", HttpStatus.NOT_FOUND)
                : ResponseEntity.ok(memberships.get(0));
    }

    @PutMapping("/management/memberships/{membershipId}/trainer")
    public ResponseEntity<?> assignMembershipTrainer(@PathVariable int membershipId,
                                                      @RequestBody TrainerAssignment assignment) {
        if (assignment == null || assignment.trainerId() == null) {
            return error("Please select a Trainer ID.", HttpStatus.BAD_REQUEST);
        }
        if (!membershipExists(membershipId)) {
            return error("Select an existing Membership ID.", HttpStatus.NOT_FOUND);
        }
        if (!trainerExists(assignment.trainerId())) {
            return error("The selected trainer does not exist.", HttpStatus.NOT_FOUND);
        }
        jdbcTemplate.update("UPDATE Memberships SET TrainerID = ? WHERE MembershipID = ?",
                assignment.trainerId(), membershipId);
        return ResponseEntity.ok(Map.of("message", "Trainer assigned to membership successfully."));
    }

    @DeleteMapping("/management/memberships/{membershipId}")
    public ResponseEntity<?> deleteManagementMembership(@PathVariable int membershipId) {
        int deleted = jdbcTemplate.update("DELETE FROM Memberships WHERE MembershipID = ?", membershipId);
        return deleted == 0
                ? error("That membership no longer exists.", HttpStatus.NOT_FOUND)
                : ResponseEntity.ok(Map.of("message", "Membership deleted successfully."));
    }

    @GetMapping("/plans")
    public List<Map<String, Object>> plans() {
        return jdbcTemplate.queryForList("SELECT PlanID AS planId, PlanName AS planName, "
            + "DurationMonths AS durationMonths, Price AS price, Description AS description "
            + "FROM MembershipPlans ORDER BY PlanID");
    }

    @PostMapping("/memberships")
    public ResponseEntity<?> createMembership(@RequestBody MembershipRequest request) {
        if (request == null || request.memberId() == null || request.planId() == null
                || request.startDate() == null || request.endDate() == null) {
            return error("Please provide the member, plan, start date, and end date.", HttpStatus.BAD_REQUEST);
        }
        try {
            LocalDate startDate = LocalDate.parse(request.startDate());
            LocalDate endDate = LocalDate.parse(request.endDate());
            Integer duration = jdbcTemplate.queryForObject(
                    "SELECT DurationMonths FROM MembershipPlans WHERE PlanID = ?", Integer.class, request.planId());
            if (duration == null) {
                return error("The selected membership plan was not found.", HttpStatus.NOT_FOUND);
            }
            if (!endDate.equals(startDate.plusMonths(duration))) {
                return error("The selected dates must cover exactly " + duration + " month(s).", HttpStatus.BAD_REQUEST);
            }
            jdbcTemplate.update("INSERT INTO Memberships "
                            + "(MemberID, PlanID, StartDate, EndDate, Status, TrainerID) "
                            + "VALUES (?, ?, ?, ?, 'Active', NULL)",
                    request.memberId(), request.planId(), Date.valueOf(startDate), Date.valueOf(endDate));
            Integer membershipId = jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Integer.class);
            Map<String, Object> plan = jdbcTemplate.queryForMap(
                    "SELECT PlanName, Price FROM MembershipPlans WHERE PlanID = ?", request.planId());
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "membershipId", membershipId, "planName", plan.get("PlanName"),
                    "amount", plan.get("Price"), "startDate", startDate.toString(),
                    "endDate", endDate.toString(), "status", "Active"));
        } catch (IllegalArgumentException exception) {
            return error("Please enter valid membership dates.", HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/management/plans")
    public List<Plan> managementPlans() {
        return jdbcTemplate.query(
                "SELECT PlanID, PlanName, DurationMonths, Price, Description "
                        + "FROM MembershipPlans ORDER BY PlanID",
                (result, rowNumber) -> new Plan(
                        result.getInt("PlanID"), result.getString("PlanName"),
                        result.getInt("DurationMonths"), result.getBigDecimal("Price"),
                        result.getString("Description")));
    }

    @GetMapping("/management/plans/{planId}")
    public ResponseEntity<?> getManagementPlan(@PathVariable int planId) {
        List<Plan> plans = jdbcTemplate.query(
                "SELECT PlanID, PlanName, DurationMonths, Price, Description "
                        + "FROM MembershipPlans WHERE PlanID = ?",
                (result, rowNumber) -> new Plan(
                        result.getInt("PlanID"), result.getString("PlanName"),
                        result.getInt("DurationMonths"), result.getBigDecimal("Price"),
                        result.getString("Description")), planId);
        return plans.isEmpty()
                ? error("Membership plan not found.", HttpStatus.NOT_FOUND)
                : ResponseEntity.ok(plans.get(0));
    }

    @PostMapping("/management/plans")
    public ResponseEntity<?> addManagementPlan(@RequestBody Plan plan) {
        String validationError = validatePlan(plan);
        if (validationError != null) {
            return error(validationError, HttpStatus.BAD_REQUEST);
        }
        try {
            jdbcTemplate.update("INSERT INTO MembershipPlans "
                            + "(PlanName, DurationMonths, Price, Description) VALUES (?, ?, ?, ?)",
                    plan.planName().trim(), plan.durationMonths(), plan.price(), plan.description().trim());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("message", "Membership plan added successfully."));
        } catch (DuplicateKeyException exception) {
            return error("That membership plan already exists.", HttpStatus.CONFLICT);
        }
    }

    @PutMapping("/management/plans/{planId}")
    public ResponseEntity<?> updateManagementPlan(@PathVariable int planId, @RequestBody Plan plan) {
        String validationError = validatePlan(plan);
        if (validationError != null) {
            return error(validationError, HttpStatus.BAD_REQUEST);
        }
        if (!planExists(planId)) {
            return error("Select an existing Plan ID before updating.", HttpStatus.NOT_FOUND);
        }
        try {
            jdbcTemplate.update("UPDATE MembershipPlans SET PlanName = ?, DurationMonths = ?, Price = ?, "
                            + "Description = ? WHERE PlanID = ?",
                    plan.planName().trim(), plan.durationMonths(), plan.price(), plan.description().trim(), planId);
            return ResponseEntity.ok(Map.of("message", "Membership plan updated successfully."));
        } catch (DuplicateKeyException exception) {
            return error("That membership plan already exists.", HttpStatus.CONFLICT);
        }
    }

    @DeleteMapping("/management/plans/{planId}")
    public ResponseEntity<?> deleteManagementPlan(@PathVariable int planId) {
        int deleted = jdbcTemplate.update("DELETE FROM MembershipPlans WHERE PlanID = ?", planId);
        return deleted == 0
                ? error("That membership plan no longer exists.", HttpStatus.NOT_FOUND)
                : ResponseEntity.ok(Map.of("message", "Membership plan deleted successfully."));
    }

    private String validateMember(Member member) {
        if (member == null || blank(member.name()) || blank(member.gender()) || "Select gender".equals(member.gender())
                || blank(member.dob()) || blank(member.phone()) || blank(member.email()) || blank(member.password())
                || blank(member.status()) || blank(member.username())) {
            return "Please complete every member detail.";
        }
        if (member.memberId() <= 0) {
            return "Member ID must be a positive whole number.";
        }
        if (!List.of("Male", "Female", "Other").contains(member.gender())) {
            return "Please select a valid gender.";
        }
        if (!List.of("Active", "Inactive").contains(member.status())) {
            return "Please select a valid member status.";
        }
        if (!PHONE_PATTERN.matcher(member.phone().trim()).matches()) {
            return "Phone number must contain exactly 10 digits.";
        }
        if (!EMAIL_PATTERN.matcher(member.email().trim()).matches()) {
            return "Please enter a valid email address.";
        }
        if (member.password().length() < 5) {
            return "Password must contain at least 5 characters.";
        }
        try {
            LocalDate dateOfBirth = LocalDate.parse(member.dob());
            if (dateOfBirth.isAfter(LocalDate.now())) {
                return "Date of birth must not be in the future.";
            }
        } catch (IllegalArgumentException exception) {
            return "Please enter a valid date of birth.";
        }
        return null;
    }

    private String validateTrainer(Trainer trainer) {
        if (trainer == null || blank(trainer.name()) || blank(trainer.gender()) || blank(trainer.phone())
                || blank(trainer.email()) || blank(trainer.specialization()) || trainer.salary() == null
                || blank(trainer.password()) || blank(trainer.status())) {
            return "Please complete every trainer detail.";
        }
        if (!List.of("Male", "Female", "Other").contains(trainer.gender())) {
            return "Please select a valid gender.";
        }
        if (!List.of("Active", "Inactive").contains(trainer.status())) {
            return "Please select a valid trainer status.";
        }
        if (!PHONE_PATTERN.matcher(trainer.phone().trim()).matches()) {
            return "Phone number must contain exactly 10 digits.";
        }
        if (!EMAIL_PATTERN.matcher(trainer.email().trim()).matches()) {
            return "Please enter a valid email address.";
        }
        if (trainer.password().length() < 5) {
            return "Password must contain at least 5 characters.";
        }
        if (trainer.salary().compareTo(BigDecimal.ZERO) <= 0) {
            return "Salary must be a positive number.";
        }
        return null;
    }

    private String validatePlan(Plan plan) {
        if (plan == null || blank(plan.planName()) || plan.durationMonths() == null || plan.price() == null
                || blank(plan.description())) {
            return "Please complete every membership plan detail.";
        }
        if (plan.durationMonths() <= 0) {
            return "Duration must be a positive whole number of months.";
        }
        if (plan.price().compareTo(BigDecimal.ZERO) <= 0) {
            return "Price must be a positive number.";
        }
        return null;
    }

    private String membershipDetailsQuery(String condition) {
        return "SELECT ms.MembershipID, ms.MemberID, m.Name AS MemberName, ms.PlanID, "
                + "p.PlanName, ms.StartDate, ms.EndDate, ms.Status, ms.TrainerID "
                + "FROM Memberships ms JOIN Members m ON m.MemberID = ms.MemberID "
                + "JOIN MembershipPlans p ON p.PlanID = ms.PlanID"
                + condition + " ORDER BY ms.MembershipID";
    }

    private MembershipDetails mapMembershipDetails(java.sql.ResultSet result, int rowNumber) throws SQLException {
        Date startDate = result.getDate("StartDate");
        Date endDate = result.getDate("EndDate");
        int trainerId = result.getInt("TrainerID");
        boolean trainerIsNull = result.wasNull();
        return new MembershipDetails(result.getInt("MembershipID"), result.getInt("MemberID"),
                result.getString("MemberName"), result.getInt("PlanID"), result.getString("PlanName"),
                startDate == null ? null : startDate.toLocalDate().toString(),
                endDate == null ? null : endDate.toLocalDate().toString(), result.getString("Status"),
            trainerIsNull ? null : trainerId);
    }

    private boolean memberExists(int memberId) {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM Members WHERE MemberID = ?", Integer.class, memberId) > 0;
    }

    private boolean trainerExists(int trainerId) {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM Trainers WHERE TrainerID = ?", Integer.class,
                trainerId) > 0;
    }

    private boolean planExists(int planId) {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM MembershipPlans WHERE PlanID = ?", Integer.class,
                planId) > 0;
    }

    private boolean membershipExists(int membershipId) {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM Memberships WHERE MembershipID = ?", Integer.class,
                membershipId) > 0;
    }

    private boolean usernameExists(String username, Integer excludedMemberId) {
        String query = excludedMemberId == null
                ? "SELECT COUNT(*) FROM Members WHERE Username = ?"
                : "SELECT COUNT(*) FROM Members WHERE Username = ? AND MemberID <> ?";
        Integer count = excludedMemberId == null
                ? jdbcTemplate.queryForObject(query, Integer.class, username.trim())
                : jdbcTemplate.queryForObject(query, Integer.class, username.trim(), excludedMemberId);
        return count != null && count > 0;
    }

    private ResponseEntity<Map<String, String>> error(String message, HttpStatus status) {
        return ResponseEntity.status(status).body(Map.of("message", message));
    }

    private boolean blank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public record LoginRequest(String username, String password) {
    }

    public record RegistrationRequest(String name, String gender, String dob, String phone,
                                      String email, String password, String username) {
    }

    public record MembershipRequest(Integer memberId, Integer planId, String startDate, String endDate) {
    }

    public record Member(int memberId, String name, String gender, String dob, String phone,
                         String email, String password, String status, String username) {
    }

    public record Trainer(Integer trainerId, String name, String gender, String phone, String email,
                          String specialization, BigDecimal salary, String password, String status) {
    }

    public record Plan(Integer planId, String planName, Integer durationMonths, BigDecimal price, String description) {
    }

    public record TrainerAssignment(Integer trainerId) {
    }

    public record MembershipDetails(Integer membershipId, Integer memberId, String memberName, Integer planId,
                                    String planName, String startDate, String endDate, String status,
                                    Integer trainerId) {
    }
}
