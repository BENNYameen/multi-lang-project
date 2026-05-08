package com.enterprise.core.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.enterprise.core.config.JwtProperties;
import com.enterprise.core.security.JwtService;
import com.enterprise.core.user.dto.LoginRequest;
import com.enterprise.core.user.dto.RegisterRequest;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

  static final JwtProperties PROPS =
      new JwtProperties(
          "dev-only-change-in-prod-use-vault-min-256-chars-please-xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx",
          3600);

  @Mock AppUserRepository users;
  @Mock PasswordEncoder encoder;

  AuthService authService;

  @BeforeEach
  void init() {
    authService = new AuthService(users, encoder, new JwtService(PROPS), PROPS);
  }

  @Test
  void login_returnsToken() {
    AppUser u = new AppUser("a@b.c", "hash", Role.BUYER);
    when(users.findByEmail("a@b.c")).thenReturn(Optional.of(u));
    when(encoder.matches("password", "hash")).thenReturn(true);
    var tok = authService.login(new LoginRequest("a@b.c", "password"));
    assertThat(tok.accessToken()).isNotBlank();
  }

  @Test
  void register_rejectsDupEmail() {
    when(users.findByEmail("x@y.z")).thenReturn(Optional.of(new AppUser("x@y.z", "h", Role.BUYER)));
    try {
      authService.register(new RegisterRequest("x@y.z", "secret", Role.BUYER));
      throw new AssertionError("expected exception");
    } catch (IllegalStateException ok) {
      assertThat(ok.getMessage()).contains("email");
    }
  }

  @Test
  void register_savesWhenFree() {
    when(users.findByEmail("n@w.io")).thenReturn(Optional.empty());
    when(encoder.encode(any())).thenReturn("encoded");
    when(users.save(any())).thenAnswer(inv -> inv.getArgument(0));
    var t = authService.register(new RegisterRequest("n@w.io", "secret", Role.BUYER));
    assertThat(t.accessToken()).isNotBlank();
  }
}
