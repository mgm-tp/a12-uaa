// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.saml.internal;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.security.saml2.core.Saml2ParameterNames;
import org.springframework.security.saml2.provider.service.authentication.AbstractSaml2AuthenticationRequest;
import org.springframework.security.saml2.provider.service.authentication.logout.Saml2LogoutRequest;

public interface SamlRepositorySupport {

	default String getStateValue(HttpServletRequest request) {
		return request.getParameter(Saml2ParameterNames.RELAY_STATE);
	}

	default String getStateValue(Saml2LogoutRequest logoutRequest) {
		return logoutRequest.getRelayState();
	}
	
	default String getStateValue(AbstractSaml2AuthenticationRequest loginRequest) {
		return loginRequest.getRelayState();
	}

}
