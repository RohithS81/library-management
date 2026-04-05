package com.library.mapper;

import com.library.dto.request.ClientRequest;
import com.library.dto.response.ClientResponse;
import com.library.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toEntity(ClientRequest request) {
        return User.builder()
                .name(request.getName())
                .username(request.getUsername())
                .password(request.getPassword())
                .build();
    }

    public ClientResponse toResponse(User user) {
        if (user == null) return null;
        return ClientResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .username(user.getUsername())
                .role(user.getRole())
                .build();
    }
}
