package com.megaboreal.authentication.infrastructure.adapter.in.security;

import com.megaboreal.authentication.domain.model.Principal;
import com.megaboreal.authentication.domain.port.out.TokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

	private final TokenService tokenService;

	public JwtAuthFilter(TokenService tokenService) {
		this.tokenService = tokenService;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
			FilterChain filterChain) throws ServletException, IOException {
		String header = request.getHeader("Authorization");
		if (header != null && header.startsWith("Bearer ")) {
			try {
				Principal principal = tokenService.validar(header.substring(7));
				var authentication = new UsernamePasswordAuthenticationToken(
						principal.email(), null,
						List.of(new SimpleGrantedAuthority("ROLE_" + principal.type())));
				authentication.setDetails(principal);
				SecurityContextHolder.getContext().setAuthentication(authentication);
			} catch (Exception ignored) {
			}
		}
		filterChain.doFilter(request, response);
	}
}
