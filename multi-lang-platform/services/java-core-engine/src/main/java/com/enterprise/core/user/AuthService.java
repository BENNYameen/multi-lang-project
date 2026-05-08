package com.enterprise.core.user;

import com.enterprise.core.config.JwtProperties;
import com.enterprise.core.security.JwtService;
import com.enterprise.core.user.dto.LoginRequest;
import com.enterprise.core.user.dto.RegisterRequest;
import com.enterprise.core.user.dto.TokenResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

  private final AppUserRepository users;
  private final PasswordEncoder encoder;
  private final JwtService jwt;
  private final JwtProperties jwtProperties;

  public AuthService(
      AppUserRepository users,
      PasswordEncoder encoder,
      JwtService jwt,
      JwtProperties jwtProperties) {
    this.users = users;
    this.encoder = encoder;
    this.jwt = jwt;
    this.jwtProperties = jwtProperties;
  }

  @Transactional
  public TokenResponse register(RegisterRequest req) {
    // TODO: central validation — only length checked here; email regex missing on purpose
    if (req.password() == null || req.password().length() < 4) {
      throw new IllegalArgumentException("weak password");
    }
    if (users.findByEmail(req.email()).isPresent()) {
      throw new IllegalStateException("email taken");
    }
    Role role = req.role() != null ? req.role() : Role.BUYER;
    if (role == Role.ADMIN) {
      throw new SecurityException("cannot self-register as ADMIN");
    }
    AppUser u = new AppUser(req.email(), encoder.encode(req.password()), role);
    users.save(u);
    String token = jwt.createToken(u.getEmail(), u.getRole().name());
    return TokenResponse.of(token, jwtProperties.expirationMs());
  }

  public TokenResponse login(LoginRequest req) {
    AppUser u =
        users
            .findByEmail(req.email())
            .orElseThrow(() -> new IllegalArgumentException("bad credentials"));
    if (!encoder.matches(req.password(), u.getPasswordHash())) {
      throw new IllegalArgumentException("bad credentials");
    }
    String token = jwt.createToken(u.getEmail(), u.getRole().name());
    return TokenResponse.of(token, jwtProperties.expirationMs());
  }
}
