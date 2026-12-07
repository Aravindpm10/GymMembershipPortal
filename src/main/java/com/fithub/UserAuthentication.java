package com.fithub;

import java.util.Map;
import java.util.Optional;

public interface UserAuthentication {
    Optional<Map<String, Object>> authenticate(String username, String password);
}
