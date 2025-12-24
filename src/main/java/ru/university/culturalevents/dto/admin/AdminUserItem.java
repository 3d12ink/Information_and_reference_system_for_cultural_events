package ru.university.culturalevents.dto.admin;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.Set;

@Value
@Builder
public class AdminUserItem {
    Long id;
    String email;
    String fullName;
    String phone;
    String status;
    Instant createdAt;
    Set<String> roles;
}
