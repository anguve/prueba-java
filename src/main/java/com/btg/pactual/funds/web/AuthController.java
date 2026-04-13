package com.btg.pactual.funds.web;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.btg.pactual.funds.config.AppProperties;
import com.btg.pactual.funds.domain.UserAccount;
import com.btg.pactual.funds.security.JwtService;
import com.btg.pactual.funds.service.AuthService;
import com.btg.pactual.funds.web.dto.LoginRequest;
import com.btg.pactual.funds.web.dto.RegisterRequest;
import com.btg.pactual.funds.web.dto.TokenResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Registro, login y obtención de JWT")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;
    private final AppProperties appProperties;

    public AuthController(AuthService authService, JwtService jwtService, AppProperties appProperties) {
        this.authService = authService;
        this.jwtService = jwtService;
        this.appProperties = appProperties;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar cliente", description = "Crea cuenta con saldo inicial. Si notificationPreference es SMS, phoneE164 obligatorio en formato E.164 (+…). Devuelve JWT para usar de inmediato.")
    public TokenResponse register(@Valid @RequestBody RegisterRequest request) {
        UserAccount user = authService.register(
                request.email(), request.password(), request.notificationPreference(), request.phoneE164());
        String token = jwtService.createAccessToken(user.getId(), user.getEmail(), user.getRole().name());
        return new TokenResponse(token, "Bearer", appProperties.getJwt().getExpirationMs() / 1000);
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Devuelve JWT de acceso.")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        String token = authService.login(request.email(), request.password());
        return new TokenResponse(token, "Bearer", appProperties.getJwt().getExpirationMs() / 1000);
    }
}
