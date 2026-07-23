package br.com.personal4u.auth_service.adapter.in.web;

import br.com.personal4u.auth_service.application.dto.*;
import br.com.personal4u.auth_service.application.port.in.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final RegisterUseCase       registerUseCase;
    private final AuthenticateUseCase   authenticateUseCase;
    private final ChangePasswordUseCase changePasswordUseCase;
    private final RefreshTokenUseCase   refreshTokenUseCase;
    private final LogoutUseCase         logoutUseCase;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResult register(@RequestBody @Valid RegisterRequest request) {
        return registerUseCase.register(
                new RegisterCommand(request.name(), request.email(), request.password())
        );
    }

    @PostMapping("/login")
    public AuthResult login(@RequestBody @Valid LoginRequest request) {
        return authenticateUseCase.authenticate(
                new LoginCommand(request.email(), request.password())
        );
    }

    @PostMapping("/change-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(
            @AuthenticationPrincipal UserDetails principal,
            @RequestBody @Valid ChangePasswordRequest request
    ) {
        changePasswordUseCase.changePassword(
                new ChangePasswordCommand(principal.getUsername(), request.currentPassword(), request.newPassword())
        );
    }

    @PostMapping("/refresh")
    @ResponseStatus(HttpStatus.OK)
    public AuthResult refreshToken(@RequestBody @Valid RefreshRequest request) {
        return refreshTokenUseCase.refreshToken(request.refreshToken());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@AuthenticationPrincipal UserDetails principal) {
        logoutUseCase.logout(UUID.fromString(principal.getUsername()));
    }
}
