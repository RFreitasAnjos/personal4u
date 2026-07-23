package br.com.personal4u.user_service.adapter.in.web;

import br.com.personal4u.user_service.adapter.in.web.dto.CreateUserRequest;
import br.com.personal4u.user_service.adapter.in.web.dto.UpdateUserRequest;
import br.com.personal4u.user_service.application.dto.CreateUserCommand;
import br.com.personal4u.user_service.application.dto.UpdateUserCommand;
import br.com.personal4u.user_service.application.dto.UserResult;
import br.com.personal4u.user_service.application.port.in.CreateUserUseCase;
import br.com.personal4u.user_service.application.port.in.DeleteUserUseCase;
import br.com.personal4u.user_service.application.port.in.GetUserByIdUseCase;
import br.com.personal4u.user_service.application.port.in.UpdateUserUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

  private final GetUserByIdUseCase getUserByIdUseCase;
  private final UpdateUserUseCase  updateUserUseCase;
  private final DeleteUserUseCase  deleteUserUseCase;
  private final CreateUserUseCase  createUserUseCase;

  /** Chamado pelo auth-service ao registrar um novo usuário. */
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public UserResult createUser(@RequestBody @Valid CreateUserRequest request) {
    return createUserUseCase.createUser(
        new CreateUserCommand(request.id(), request.tenantId(), request.name(), request.email(), request.role())
    );
  }

  @GetMapping("/me")
  public UserResult getMe(@AuthenticationPrincipal UserDetails principal) {
    return getUserByIdUseCase.getUserById(UUID.fromString(principal.getUsername()));
  }

  @PutMapping("/me")
  public UserResult updateMe(
      @AuthenticationPrincipal UserDetails principal,
      @RequestBody @Valid UpdateUserRequest request
  ) {
    return updateUserUseCase.updateUser(
        UUID.fromString(principal.getUsername()),
        new UpdateUserCommand(request.name(), request.phone(), request.avatarUrl())
    );
  }

  @DeleteMapping("/me")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteMe(@AuthenticationPrincipal UserDetails principal) {
    deleteUserUseCase.deleteUser(UUID.fromString(principal.getUsername()));
  }

  @GetMapping("/{id}")
  public UserResult getById(@PathVariable UUID id) {
    return getUserByIdUseCase.getUserById(id);
  }
}
