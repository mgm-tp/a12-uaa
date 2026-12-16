// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.principal;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import jakarta.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.mgmtp.a12.uaa.authentication.jwt.JwtTokenData;
import com.mgmtp.a12.uaa.authentication.principal.PrincipalAdapter;
import com.mgmtp.a12.uaa.authentication.principal.PrincipalCreator;
import com.mgmtp.a12.uaa.example.principal.extension.ExtendedPrincipal;

//
//@Component
//@Primary
public class CustomPrincipalCreator implements PrincipalCreator<UserDetails> {
	protected static final Logger LOGGER = LoggerFactory.getLogger(CustomPrincipalCreator.class);
	@Inject
	private PrincipalAdapter<?> principalFactory;

	@Override
	public UserDetails createPrincipal(JwtTokenData tokenData) {
		if (isUaaSilentRenewRequestCalled()) {
			if (tokenData.getPrincipal() instanceof ExtendedPrincipal extendedPrincipal) {
				Map<String, Object> attributes = extendedPrincipal.getAdditionalProperties();
				attributes.put("mepiToken", UUID.randomUUID().toString());
				LOGGER.info("Renew successfully with new mepiToken: {}", attributes.get("mepiToken"));
				extendedPrincipal.setAdditionalProperties(attributes);
				return extendedPrincipal;
			}
		}
		return Optional.ofNullable(tokenData.getPrincipal())
			.orElseGet(() -> principalFactory.createPrincipal(tokenData.getUsername(), tokenData.getAuthorities()));
	}

	private boolean isUaaSilentRenewRequestCalled() {
		return RequestContextHolder.getRequestAttributes() != null &&
			RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes servletRequestAttributes &&
			"/uaa-authentication/token".equals(servletRequestAttributes.getRequest().getRequestURI());
	}
}
