package com.pharmacy.pharmacy_sell_server.config;

import com.pharmacy.pharmacy_sell_server.model.User;
import com.pharmacy.pharmacy_sell_server.model.enums.Role;
import com.pharmacy.pharmacy_sell_server.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository repository;
    private final PasswordEncoder encoder;

    @Value("${app.admin.login}")    private String adminLogin;
    @Value("${app.admin.password}") private String adminPassword;
    @Value("${app.admin.full-name:Администратор}")private String adminFullName;

    @Override
    public void run(String... args){
        if (repository.findByLogin(adminLogin).isEmpty()){
            User admin = new User();
            admin.setLogin(adminLogin);
            admin.setPasswordHash(encoder.encode(adminPassword));
            admin.setFullName(adminFullName);
            admin.setRole(Role.ADMIN);
            admin.setActive(true);
            repository.save(admin);
        }
    }
}
