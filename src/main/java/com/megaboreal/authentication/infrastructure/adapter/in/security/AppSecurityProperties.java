package com.megaboreal.authentication.infrastructure.adapter.in.security;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.security")
public class AppSecurityProperties {

	private Oidc oidc = new Oidc();
	private String jwtAudience = "";
	private String invitationBaseUrl = "http://localhost:8080";
	private Cors cors = new Cors();

	public Oidc getOidc() {
		return oidc;
	}

	public void setOidc(Oidc oidc) {
		this.oidc = oidc;
	}

	public String getJwtAudience() {
		return jwtAudience;
	}

	public void setJwtAudience(String jwtAudience) {
		this.jwtAudience = jwtAudience;
	}

	public String getInvitationBaseUrl() {
		return invitationBaseUrl;
	}

	public void setInvitationBaseUrl(String invitationBaseUrl) {
		this.invitationBaseUrl = invitationBaseUrl;
	}

	public Cors getCors() {
		return cors;
	}

	public void setCors(Cors cors) {
		this.cors = cors;
	}

	public static class Cors {

		private List<String> allowedOrigins = List.of("http://localhost:3000");

		public List<String> getAllowedOrigins() {
			return allowedOrigins;
		}

		public void setAllowedOrigins(List<String> allowedOrigins) {
			this.allowedOrigins = allowedOrigins;
		}
	}

	public static class Oidc {

		private String issuerUri = "";
		private String jwkSetUri = "";

		public String getIssuerUri() {
			return issuerUri;
		}

		public void setIssuerUri(String issuerUri) {
			this.issuerUri = issuerUri;
		}

		public String getJwkSetUri() {
			return jwkSetUri;
		}

		public void setJwkSetUri(String jwkSetUri) {
			this.jwkSetUri = jwkSetUri;
		}
	}
}
