package com.airbnb.services;

import com.airbnb.dtos.LoginRequestDto;
import com.airbnb.dtos.RegisterRequestDto;
import com.airbnb.dtos.UserResponseDto;
import com.airbnb.exceptions.ConflictException;
import com.airbnb.exceptions.NotFoundException;
import com.airbnb.models.Role;
import com.airbnb.models.User;
import com.airbnb.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Value("${app.cookie.secure:true}")
    private boolean cookieSecure;

    public record AuthResult(UserResponseDto user, ResponseCookie cookie) {}

    public AuthResult register(RegisterRequestDto registerRequestDto) {
        if (userRepository.findByEmail(registerRequestDto.email()).isPresent()) {
            throw new ConflictException("Email is already taken");
        }

        User user = new User();
        user.setName(registerRequestDto.name());
        user.setLastname(registerRequestDto.lastname());
        user.setEmail(registerRequestDto.email());
        user.setPassword(passwordEncoder.encode(registerRequestDto.password()));

        if (registerRequestDto.role() != null && registerRequestDto.role().equalsIgnoreCase("HOST")) {
            user.setRole(Role.HOST);
        } else {
            user.setRole(Role.GUEST);
        }

        User savedUser = userRepository.save(user);

        String jwtToken = jwtService.generateToken(savedUser);
        ResponseCookie cookie = generateJwtCookie(jwtToken);

        return new AuthResult(UserResponseDto.from(savedUser), cookie);
    }

    public AuthResult login(LoginRequestDto loginRequestDto) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequestDto.email(), loginRequestDto.password())
        );

        User user = userRepository.findByEmail(loginRequestDto.email()).orElseThrow(() -> new NotFoundException("User not found"));

        String jwtToken = jwtService.generateToken(user);
        ResponseCookie cookie = generateJwtCookie(jwtToken);

        return new AuthResult(UserResponseDto.from(user), cookie);
    }

    public ResponseCookie generateJwtCookie(String jwt){
        return ResponseCookie.from("jwt", jwt)
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(24 * 60 * 60)
                .sameSite("Lax")
                .build();
    }

    public ResponseCookie getCleanJwtCookie(){
        return ResponseCookie.from("jwt", "")
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(0)
                .sameSite("Lax")
                .build();
    }
}
