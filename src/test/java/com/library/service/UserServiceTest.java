package com.library.service;

import com.library.dto.request.ClientRequest;
import com.library.dto.response.ClientResponse;
import com.library.entity.User;
import com.library.mapper.UserMapper;
import com.library.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Unit Tests")
class UserServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private UserMapper userMapper;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks private UserService userService;

    private ClientRequest sampleRequest;
    private User sampleUser;
    private ClientResponse sampleResponse;

    @BeforeEach
    void setUp() {
        sampleRequest = new ClientRequest();
        sampleRequest.setName("Alice");
        sampleRequest.setUsername("alice_client");
        sampleRequest.setPassword("password");

        sampleUser = User.builder()
                .id(1L)
                .name("Alice")
                .username("alice_client")
                .password("encoded_password")
                .role("ROLE_CLIENT")
                .build();

        sampleResponse = ClientResponse.builder()
                .id(1L)
                .name("Alice")
                .username("alice_client")
                .role("ROLE_CLIENT")
                .build();
    }

    @Test
    @DisplayName("createUser: should persist and return user response")
    void createUser_success() {
        when(userMapper.toEntity(sampleRequest)).thenReturn(sampleUser);
        when(passwordEncoder.encode(any())).thenReturn("encoded_password");
        when(userRepository.save(sampleUser)).thenReturn(sampleUser);
        when(userMapper.toResponse(sampleUser)).thenReturn(sampleResponse);

        ClientResponse result = userService.createUser(sampleRequest);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Alice");

        verify(userRepository, times(1)).save(sampleUser);
    }

    @Test
    @DisplayName("getAllClients: should return list of users with ROLE_CLIENT")
    void getAllClients_success() {
        when(userRepository.findByRole("ROLE_CLIENT")).thenReturn(List.of(sampleUser));
        when(userMapper.toResponse(sampleUser)).thenReturn(sampleResponse);

        List<ClientResponse> result = userService.getAllClients();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Alice");
        verify(userRepository, times(1)).findByRole("ROLE_CLIENT");
    }
}
