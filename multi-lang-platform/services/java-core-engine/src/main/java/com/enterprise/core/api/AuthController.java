package com.enterprise.core.api;

import com.enterprise.core.user.AuthService;
import com.enterprise.core.user.dto.LoginRequest;
import com.enterprise.core.user.dto.RegisterRequest;
import com.enterprise.core.user.dto.TokenResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

  private final AuthService authService;

  public AuthController(AuthService authService) {
    this.authService = authService;
  }

  @PostMapping("/register")
  public ResponseEntity<TokenResponse> register(@RequestBody RegisterRequest body) {
    return ResponseEntity.ok(authService.register(body));
  }

  @PostMapping("/login")
  public ResponseEntity<TokenResponse> login(@RequestBody LoginRequest body) {
    return ResponseEntity.ok(authService.login(body));
  }
}
