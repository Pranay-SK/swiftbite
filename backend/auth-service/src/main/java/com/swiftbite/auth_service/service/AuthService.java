
package com.swiftbite.auth_service.service;

import com.swiftbite.auth_service.dto.AuthResponse;
import com.swiftbite.auth_service.dto.LoginRequest;
import com.swiftbite.auth_service.dto.RegisterRequest;
import com.swiftbite.auth_service.entity.Role;
import com.swiftbite.auth_service.entity.User;
import com.swiftbite.auth_service.repository.UserRepository;
import com.swiftbite.auth_service.security.JwtService;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already registered");
        }

        String encodedPassword =
                passwordEncoder.encode(request.getPassword());

        User user = new User(
                request.getFullName().trim(),
                email,
                encodedPassword,
                Role.CUSTOMER
        );

        userRepository.save(user);

        return new AuthResponse(
                "Registration successful",
                user.getEmail(),
                user.getRole().name()
        );
    }

    @Transactional
    public AuthResponse registerRestaurantOwner(RegisterRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already registered");
        }

        String encodedPassword =
                passwordEncoder.encode(request.getPassword());

        User user = new User(
                request.getFullName().trim(),
                email,
                encodedPassword,
                Role.RESTAURANT_OWNER
        );

        userRepository.save(user);

        return new AuthResponse(
                "Restaurant owner registration successful",
                user.getEmail(),
                user.getRole().name()
        );
    }

    @Transactional
    public AuthResponse registerDeliveryPartner(RegisterRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already registered");
        }

        String encodedPassword =
                passwordEncoder.encode(request.getPassword());

        User user = new User(
                request.getFullName().trim(),
                email,
                encodedPassword,
                Role.DELIVERY_PARTNER
        );

        userRepository.save(user);

        return new AuthResponse(
                "Delivery partner registration successful",
                user.getEmail(),
                user.getRole().name()
        );
    }


    public AuthResponse login(LoginRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid email or password"
                        )
                );

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            throw new IllegalArgumentException(
                    "Invalid email or password"
            );
        }

String token = jwtService.generateToken(
        user.getId(),
        user.getEmail(),
        user.getRole().name()
);

        return new AuthResponse(
                "Login successful",
                user.getEmail(),
                user.getRole().name(),
                token
        );
    }
}
