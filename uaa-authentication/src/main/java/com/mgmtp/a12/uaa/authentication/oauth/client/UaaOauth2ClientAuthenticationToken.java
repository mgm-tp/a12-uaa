// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.oauth.client;

import java.util.Collection;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.util.Assert;

public class UaaOauth2ClientAuthenticationToken extends AbstractAuthenticationToken {
	private UserDetails principal;
	private String authorizedClientRegistrationId;
	private OAuth2User oAuth2UserPrincipal;

	public UaaOauth2ClientAuthenticationToken(UserDetails principal,
		Collection<? extends GrantedAuthority> authorities, String authorizedClientRegistrationId, OAuth2User oAuth2UserPrincipal) {
		super(authorities);
		Assert.notNull(principal, "principal cannot be null");
		Assert.hasText(authorizedClientRegistrationId, "authorizedClientRegistrationId cannot be empty");
		this.principal = principal;
		this.authorizedClientRegistrationId = authorizedClientRegistrationId;
		this.setAuthenticated(true);
		this.oAuth2UserPrincipal = oAuth2UserPrincipal;
	}

	public OAuth2User getoAuth2UserPrincipal() {
		return oAuth2UserPrincipal;
	}

	@Override public Object getCredentials() {
		return "";
	}

	@Override public UserDetails getPrincipal() {
		return principal;
	}

	public String getAuthorizedClientRegistrationId() {
		return authorizedClientRegistrationId;
	}
}
