package com.timcritt.tfg.infrastructure.web.controller;

import com.timcritt.tfg.application.port.inbound.UserUseCase;
import com.timcritt.tfg.domain.model.Role;
import com.timcritt.tfg.domain.model.aggregate.user.User;
import com.timcritt.tfg.infrastructure.web.UserDtoMapper;
import com.timcritt.tfg.infrastructure.web.dto.UserDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.timcritt.tfg.infrastructure.security.CustomUserPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import java.util.Objects;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    private final UserUseCase useCase;

    public UserController(UserUseCase useCase) {
        this.useCase = useCase;
    }



    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getById(
            @PathVariable Long id, Authentication authentication) {

        if (!isOwner(authentication, id) && !isAdmin(authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        log.info("GET /api/users/{}", id);

        var user = useCase.getUserById(id);
        log.debug("Found user id={} username={} email={}", user.getId(), user.getUsername(), user.getEmail());

        return ResponseEntity.ok(UserDtoMapper.toDto(user));
    }

    //Should only be for admins
    @GetMapping("/teachers")
    public List<UserDto> getAllTeachers() {
        log.info("GET /api/users");

        List<User> users = useCase.getAllUsersByRole(Role.TEACHER);
        return users.stream().map(UserDtoMapper::toDto).collect(Collectors.toList());

    }

    //Should only be for self
    @PatchMapping("/{id}")
    public ResponseEntity<UserDto> update(
            @PathVariable Long id,
            @RequestBody UserDto dto,
            Authentication authentication) {

        if (!isOwner(authentication, id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(
                UserDtoMapper.toDto(
                        useCase.updateUser(id, dto.getUsername(), dto.getName(), dto.getSurname(), dto.getEmail())
                )
        );
    }

    //Should only be for admins
    @DeleteMapping("/{id}/roles/{role}")
    public ResponseEntity<UserDto> removeRole(@PathVariable Long id, @PathVariable Role role) {
        log.info("DELETE /api/users/{}/roles/{}", id, role);
        return ResponseEntity.ok(UserDtoMapper.toDto(useCase.removeRole(id, role)));
    }

    //Should only be for admins
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        useCase.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    private boolean isOwner(Authentication authentication, Long userId) {
        return authentication != null
                && authentication.getPrincipal() instanceof CustomUserPrincipal principal
                && Objects.equals(principal.getId(), userId);
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication != null
                && authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }
}
