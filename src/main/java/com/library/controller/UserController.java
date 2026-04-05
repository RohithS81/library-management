package com.library.controller;

import com.library.dto.request.ClientRequest;
import com.library.dto.response.ApiResponse;
import com.library.dto.response.ClientResponse;
import com.library.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/clients")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User management endpoints")
public class UserController {

    private final UserService userService;

    @GetMapping
    @PreAuthorize("hasRole('LIBRARIAN')")
    @Operation(summary = "Get all client users (LIBRARIAN only)")
    public ResponseEntity<ApiResponse<List<ClientResponse>>> getAllClients() {
        List<ClientResponse> users = userService.getAllClients();
        return ResponseEntity.ok(ApiResponse.success(users, "Clients retrieved successfully"));
    }

    @PostMapping
    @Operation(summary = "Register a new user")
    public ResponseEntity<ApiResponse<ClientResponse>> createUser(@Valid @RequestBody ClientRequest request) {
        ClientResponse response = userService.createUser(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.getId())
                .toUri();

        return ResponseEntity.created(location)
                .body(ApiResponse.success(response, "User created successfully"));
    }
}
