// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.principal.basic;

import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;

import com.mgmtp.a12.uaa.authentication.saml.SamlPrincipal;

public class BasicSamlPrincipal extends BasicPrincipal implements SamlPrincipal {

	private String relayingPartyRegistration;

	public BasicSamlPrincipal(String username, String password, Collection<? extends GrantedAuthority> authorities, Object extendedData) {
		super(username, password, authorities, extendedData);
	}

	@Override
	public String getRelyingPartyRegistrationId() {
		return relayingPartyRegistration;
	}

	public void setRelayingPartyRegistration(String relayingPartyRegistration) {
		this.relayingPartyRegistration = relayingPartyRegistration;
	}

	@Override
	public String getName() {
		return getUsername();
	}
}
