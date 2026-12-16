// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.principal;

import org.springframework.security.core.userdetails.UserDetails;

import com.mgmtp.a12.uaa.authentication.principal.ExternalPrincipal;

public class CustomExternalPrincipal implements ExternalPrincipal {
	private UserDetails userDetails;

	CustomExternalPrincipal(UserDetails userDetails) {
		this.userDetails = userDetails;
	}

	private String customData;

	public String getCustomData() {
		return customData;
	}

	public void setCustomData(String customData) {
		this.customData = customData;
	}

	@Override 
	public String getUsername() {
		return userDetails.getUsername();
	}

	@Override 
	public String getDisplayName() {
		return userDetails.getUsername();
	}
}
