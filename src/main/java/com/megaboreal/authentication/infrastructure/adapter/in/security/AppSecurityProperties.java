package com.megaboreal.authentication.infrastructure.adapter.in.security;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.security")
public class AppSecurityProperties {

	private Oidc oidc = new Oidc();
	private String jwtAudience = "";
	private String invitationBaseUrl = "http://localhost:8080";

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
