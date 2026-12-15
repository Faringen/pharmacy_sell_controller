package com.pharmacy.pharmacy_sell_server.controller;

import com.pharmacy.pharmacy_sell_server.dto.request.PasswordRequest;
import com.pharmacy.pharmacy_sell_server.dto.request.UserCreateRequest;
import com.pharmacy.pharmacy_sell_server.dto.request.UserUpdateRequest;
import com.pharmacy.pharmacy_sell_server.dto.response.UserResponse;
import com.pharmacy.pharmacy_sell_server.model.User;
import com.pharmacy.pharmacy_sell_server.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class UserController {
    private final UserService userService;

    @GetMapping
    public List<UserResponse> all() {
        return userService.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody UserCreateRequest req) {
        return userService.create(req);
    }

    @PutMapping("/{id}")
    public UserResponse update(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest req,
                               @AuthenticationPrincipal User current) {
        return userService.update(id, req, current);
    }

    @PatchMapping("/{id}/active")
    public void setActive(@PathVariable Long id, @RequestParam boolean value,
                          @AuthenticationPrincipal User current) {
        userService.setActive(id, value, current);
    }

    @PutMapping("/{id}/password")
    public void changePassword(@PathVariable Long id, @Valid @RequestBody PasswordRequest req) {
        userService.changePassword(id, req.password());
    }
}
