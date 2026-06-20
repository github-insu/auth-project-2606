package com.example.auth_server_2606.jwt;

import com.example.auth_server_2606.exception.ApiErrorResponse;
import com.example.auth_server_2606.jwt.exception.InvalidTokenSignatureException;
import com.example.auth_server_2606.jwt.exception.InvalidTokenFormException;
import com.example.auth_server_2606.jwt.exception.ExpiredTokenException;
import com.example.auth_server_2606.service.IdentityRole;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtProvider jwtProvider;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String token = resolveToken(request);

        if (token != null) {
            try {
                Claims claims = jwtProvider.extractPayloadBy(token);

                Authentication authentication = createAuthentication(claims);

                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (InvalidTokenFormException e) {
                // Access Token 형식이 아닌 상황
                SecurityContextHolder.clearContext();
                createJsonErrorMessage(response, HttpStatus.UNAUTHORIZED, "INVALID TOKEN FORM");
            } catch (InvalidTokenSignatureException e) {
                // 변조 또는 서명키가 잘못된 상황
                SecurityContextHolder.clearContext();
                createJsonErrorMessage(response, HttpStatus.UNAUTHORIZED, "INVALID TOKEN SIGNATURE");
            } catch (ExpiredTokenException e) {
                // Front에게 refresh token 전송해달라고 요청하기
                SecurityContextHolder.clearContext();
                createJsonErrorMessage(response, HttpStatus.UNAUTHORIZED, "EXPIRED TOKEN");
            }
        }

        filterChain.doFilter(request, response);
    }

    private Authentication createAuthentication(Claims claims) {
        Long identityId = Long.valueOf(claims.getSubject());
        IdentityRole role = claims.get("role", IdentityRole.class);

        return new UsernamePasswordAuthenticationToken(
                identityId,
                null,
                List.of(new SimpleGrantedAuthority(role.name()))
        );
    }


    private String resolveToken(HttpServletRequest request) {

        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authorization == null) {
            return null;
        }

        if (!authorization.startsWith("Bearer ")) {
            return null;
        }

        return authorization.substring(7);
    }
}
