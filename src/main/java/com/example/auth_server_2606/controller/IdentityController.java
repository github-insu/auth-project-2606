package com.example.auth_server_2606.controller;

import com.example.auth_server_2606.controller.dto.RegistryIdentityRequest;
import com.example.auth_server_2606.controller.dto.RegistryIdentityResponse;
import com.example.auth_server_2606.controller.dto.SignInRequest;
import com.example.auth_server_2606.controller.dto.SignInResponse;
import com.example.auth_server_2606.service.IdentityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class IdentityController {

    private final IdentityService identityService;

    @PostMapping("/identities")
    public RegistryIdentityResponse registry(@RequestBody @Valid RegistryIdentityRequest request) {
        return identityService.registry(request);
    }

    @PostMapping("/auth/sign-in")
    public SignInResponse signIn(@RequestBody @Valid SignInRequest request) {
        return identityService.signIn(request);
    }
}
