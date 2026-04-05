package com.library.service;

import com.library.dto.request.ClientRequest;
import com.library.dto.response.ClientResponse;
import com.library.entity.User;
import com.library.exception.UserAlreadyExistsException;
import com.library.mapper.UserMapper;
import com.library.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public ClientResponse createUser(ClientRequest request) {
        log.info("Creating new user: name='{}', username='{}'", request.getName(), request.getUsername());

        if (userRepository.existsByUsername(request.getUsername())) {
            log.warn("Username '{}' already exists", request.getUsername());
            throw new UserAlreadyExistsException(request.getUsername());
        }
        
        User user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("ROLE_CLIENT"); // Default for web-registered users

        User saved = userRepository.save(user);
        log.info("User created with id={}", saved.getId());
        return userMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ClientResponse> getAllClients() {
        log.info("Fetching all client users (ROLE_CLIENT)");
        return userRepository.findByRole("ROLE_CLIENT").stream()
                .map(userMapper::toResponse)
                .collect(Collectors.toList());
    }
}
