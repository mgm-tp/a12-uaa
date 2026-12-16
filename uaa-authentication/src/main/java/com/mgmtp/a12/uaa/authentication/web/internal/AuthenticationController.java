// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.web.internal;

import java.util.Optional;

import jakarta.inject.Inject;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties;
import com.mgmtp.a12.uaa.authentication.config.client.ClientSelfconfiguration;
import com.mgmtp.a12.uaa.authentication.config.client.ClientSelfconfigurationBuilder;
import com.mgmtp.a12.uaa.authentication.principal.ExternalPrincipal;
import com.mgmtp.a12.uaa.authentication.principal.internal.PrincipalConverterService;
import com.mgmtp.a12.uaa.authentication.principal.internal.UAAExternalUserDetailsImpl;
import com.mgmtp.a12.uaa.authentication.profile.ProfileMetadata;
import com.mgmtp.a12.uaa.authentication.profile.UserProfile;
import com.mgmtp.a12.uaa.authentication.profile.UserProfileCustomizer;

@RestController
@ResponseBody
@RequestMapping("#{T(org.apache.commons.lang3.StringUtils).removeEnd('${mgmtp.a12.uaa.authentication.context-path:/}', '/')}/uaa-authentication")
public class AuthenticationController {

	@Inject
	private PrincipalConverterService principalConverterService;

	@Inject
	private AuthenticationProperties authenticationProperties;

	@Inject
	private ObjectProvider<UserProfileCustomizer> userProfileCustomizers;

	@GetMapping(value = "selfconfigure", produces = MediaType.APPLICATION_JSON_VALUE)
	public ClientSelfconfiguration selfConfiguration() {
		return ClientSelfconfigurationBuilder
			.withConfiguration(authenticationProperties)
			.build();
	}

	@GetMapping(value = "currentUser", produces = MediaType.APPLICATION_JSON_VALUE)
	public ExternalPrincipal currentUser() {
		return toExternalPrincipal(requireAuthentication("currentUser"));
	}

	@GetMapping(value = "userProfile", produces = MediaType.APPLICATION_JSON_VALUE)
	public UserProfile userProfile() {
		Authentication authentication = requireAuthentication("userProfile");
		ProfileMetadata metadata = new ProfileMetadata(authenticationProperties.getProfile());
		UserProfile profile = new UserProfile(toExternalPrincipal(authentication), metadata);
		userProfileCustomizers.orderedStream().forEach(customizer -> customizer.customize(profile));
		return profile;
	}

	private static Authentication requireAuthentication(String endpoint) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		return Optional.ofNullable(authentication).orElseThrow(() -> new IllegalStateException(
			"No user in the security context, the [" + endpoint + "] endpoint requires an authenticated user"));
	}

	private ExternalPrincipal toExternalPrincipal(Authentication authentication) {
		Object principal = authentication.getPrincipal();
		if (principal instanceof UserDetails details) {
			return principalConverterService.convertPrincipal(details);
		}
		return new UAAExternalUserDetailsImpl(principal.toString(), principal.toString());
	}

}
