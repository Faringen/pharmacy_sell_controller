package com.pharmacy.pharmacy_sell_server.dto.response;

import com.pharmacy.pharmacy_sell_server.model.User;
import com.pharmacy.pharmacy_sell_server.model.enums.Role;

public record UserResponse(Long id, String login, String fullName, Role role, boolean active) {
    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getLogin(), u.getFullName(), u.getRole(), u.isActive());
    }
}