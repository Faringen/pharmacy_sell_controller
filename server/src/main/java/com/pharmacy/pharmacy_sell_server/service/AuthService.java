package com.pharmacy.pharmacy_sell_server.service;

import com.pharmacy.pharmacy_sell_server.dto.security.LoginRequest;
import com.pharmacy.pharmacy_sell_server.dto.security.TokenResponse;
import com.pharmacy.pharmacy_sell_server.model.User;
import com.pharmacy.pharmacy_sell_server.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepo;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public TokenResponse login(LoginRequest request){
        User user = userRepo.findByLogin(request.login())
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Неверный логин или пароль"));
        if(!encoder.matches(request.password(), user.getPasswordHash())){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Неверный логин или пароль");
        }
        if (!user.isActive()){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Учетная запись заблокирована");
        }
        return new TokenResponse(jwtService.generateToken(user), user.getRole().name(), user.getFullName());
    }
}
