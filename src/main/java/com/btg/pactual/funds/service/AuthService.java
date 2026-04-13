package com.btg.pactual.funds.service;

import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.btg.pactual.funds.config.AppProperties;
import com.btg.pactual.funds.domain.NotificationPreference;
import com.btg.pactual.funds.domain.UserAccount;
import com.btg.pactual.funds.domain.UserRole;
import com.btg.pactual.funds.exception.BusinessRuleException;
import com.btg.pactual.funds.exception.InvalidCredentialsException;
import com.btg.pactual.funds.repository.UserAccountRepository;
import com.btg.pactual.funds.security.JwtService;

@Service
public class AuthService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AppProperties appProperties;

    public AuthService(
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AppProperties appProperties) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.appProperties = appProperties;
    }

    public UserAccount register(
            String email, String rawPassword, NotificationPreference preference, String phoneE164) {
        if (userAccountRepository.existsByEmail(email)) {
            throw new BusinessRuleException("El correo ya está registrado");
        }
        UserAccount user = new UserAccount();
        user.setId(UUID.randomUUID().toString());
        user.setEmail(email.toLowerCase().trim());
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setRole(UserRole.CLIENT);
        user.setBalanceCop(appProperties.getInitialBalanceCop());
        user.setNotificationPreference(preference);
        if (preference == NotificationPreference.SMS) {
            user.setPhoneE164(phoneE164);
        } else {
            user.setPhoneE164(null);
        }
        return userAccountRepository.save(user);
    }

    public String login(String email, String rawPassword) {
        UserAccount user = userAccountRepository
                .findByEmail(email.toLowerCase().trim())
                .orElseThrow(() -> new InvalidCredentialsException("Credenciales inválidas"));
        if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            throw new InvalidCredentialsException("Credenciales inválidas");
        }
        return jwtService.createAccessToken(user.getId(), user.getEmail(), user.getRole().name());
    }
}
