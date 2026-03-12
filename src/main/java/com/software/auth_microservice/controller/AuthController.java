package com.software.auth_microservice.controller;

import com.software.auth_microservice.dto.LoginRequest;
import com.software.auth_microservice.dto.LoginResponse;
import com.software.auth_microservice.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api/v{version}/auth", version = "1")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * Endpoint para autenticar un usuario
     * 
     * @param loginRequest con usuario y contraseña
     * @return LoginResponse con resultado de la autenticación
     * @throws Exception
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest) throws Exception {
        return ResponseEntity.ok(authService.authenticate(loginRequest));
    }

}
