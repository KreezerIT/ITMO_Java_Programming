package kreezerit.service;

import kreezerit.clientsrpc.OwnerServiceRpcClient;
import kreezerit.dto.CreateUserRequest;
import kreezerit.dto.UserDto;
import kreezerit.entity.User;
import kreezerit.util.RoleType;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final OwnerServiceRpcClient ownerRpcClient;

    @Transactional
    public UserDto registerUserWithOwner(CreateUserRequest request) {
        if (userService.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .roles(Set.of(RoleType.ROLE_USER))
                .owner_id(ownerRpcClient.createOwnerForUsername(request.getUsername()))
                .build();

        userService.save(user);

        return userToDto(user);
    }

    public Map<String, String> logout() {
        return Map.of("message", "Logged out successfully. Remove token");
    }

    public static UserDto userToDto(User user) {
        return new UserDto(user.getId(), user.getUsername());
    }
}
