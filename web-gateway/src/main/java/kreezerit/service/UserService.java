package kreezerit.service;

import kreezerit.entity.User;
import kreezerit.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }


    public User save(User user) {
        return userRepository.save(user);
    }
}