package com.pharmacy.pharmacy_sell_server.service;

import com.pharmacy.pharmacy_sell_server.dto.request.UserCreateRequest;
import com.pharmacy.pharmacy_sell_server.dto.request.UserUpdateRequest;
import com.pharmacy.pharmacy_sell_server.dto.response.UserResponse;
import com.pharmacy.pharmacy_sell_server.exception.BusinessException;
import com.pharmacy.pharmacy_sell_server.model.User;
import com.pharmacy.pharmacy_sell_server.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepo;
    private final PasswordEncoder encoder;

    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return userRepo.findAll(Sort.by("fullName")).stream().map(UserResponse::from).toList();
    }

    @Transactional
    public UserResponse create(UserCreateRequest req) {
        if (userRepo.existsByLogin(req.login())) {
            throw BusinessException.conflict("Пользователь с таким логином уже есть");
        }
        User u = new User();
        u.setLogin(req.login());
        u.setPasswordHash(encoder.encode(req.password()));
        u.setFullName(req.fullName());
        u.setRole(req.role());
        u.setActive(true);
        return UserResponse.from(userRepo.save(u));
    }

    @Transactional
    public UserResponse update(Long id, UserUpdateRequest req, User current) {
        User u = find(id);
        if (id.equals(current.getId()) && req.role() != current.getRole()) {
            throw BusinessException.badRequest("Нельзя менять собственную роль");
        }
        u.setFullName(req.fullName());
        u.setRole(req.role());
        return UserResponse.from(u);
    }

    @Transactional
    public void setActive(Long id, boolean active, User current) {
        if (id.equals(current.getId()) && !active) {
            throw BusinessException.badRequest("Нельзя заблокировать самого себя");
        }
        find(id).setActive(active);
    }

    @Transactional
    public void changePassword(Long id, String newPassword) {
        find(id).setPasswordHash(encoder.encode(newPassword));
    }

    private User find(Long id) {
        return userRepo.findById(id)
                .orElseThrow(() -> BusinessException.notFound("Пользователь не найден"));
    }
}