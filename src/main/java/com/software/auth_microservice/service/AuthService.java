package com.software.auth_microservice.service;

import com.software.auth_microservice.dto.LoginRequest;
import com.software.auth_microservice.dto.LoginResponse;
import com.software.auth_microservice.entity.User;
import com.software.auth_microservice.exception.ApiException;
import com.software.auth_microservice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * Autentica un usuario con su usuario y contraseña
     * 
     * @param loginRequest objeto con usuario y contraseña
     * @return LoginResponse con resultado de la autenticación
     * 
     */
    public LoginResponse authenticate(LoginRequest loginRequest) {

        LoginResponse response = new LoginResponse();

        Optional<User> userOptional = userRepository.findByUsername(loginRequest.getUsername());

        if (userOptional.isEmpty())
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Usuario o contraseña incorrectos");

        User user = userOptional.get();

        // Validar que el usuario esté activo
        if (!user.getIsActive())
            throw new ApiException(HttpStatus.UNAUTHORIZED, "El usuario está inactivo");

        // Autenticación exitosa
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());

        return response;
    }

    /**
     * Registra un nuevo usuario
     * 
     * @param user objeto con los datos del usuario
     * @return Usuario registrado o null si ya existe
     */
    public User register(User user) {
        // Validar que el usuario no exista
        if (userRepository.existsByUsername(user.getUsername())) {
            return null;
        }

        if (userRepository.existsByEmail(user.getEmail())) {
            return null;
        }

        return userRepository.save(user);
    }
}
