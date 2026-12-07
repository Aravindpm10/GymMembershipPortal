package com.fithub;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class JdbcUserAuthentication implements UserAuthentication {
    private final JdbcTemplate jdbcTemplate;

    public JdbcUserAuthentication(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Map<String, Object>> authenticate(String username, String password) {
        List<Map<String, Object>> admins = jdbcTemplate.queryForList(
                "SELECT AdminID FROM Admin WHERE Username = ? AND Password = ?", username, password);
        if (!admins.isEmpty()) {
            return Optional.of(Map.of("role", "admin", "username", username));
        }

        List<Map<String, Object>> members = jdbcTemplate.queryForList(
                "SELECT MemberID FROM Members WHERE Username = ? AND Password = ? AND Status = 'Active'",
                username, password);
        if (!members.isEmpty()) {
            return Optional.of(Map.of("role", "member", "username", username,
                    "memberId", members.get(0).get("MemberID")));
        }
        return Optional.empty();
    }
}
