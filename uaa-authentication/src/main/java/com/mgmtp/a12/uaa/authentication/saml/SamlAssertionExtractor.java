// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.saml;

import org.springframework.security.saml2.provider.service.authentication.OpenSaml5AuthenticationProvider.ResponseToken;

/**
 * Extract assertions from SAML response and create user principal out of it.  
 *
 */
public interface SamlAssertionExtractor {

	/**
	 * Extract data from a SAML response token.
	 * <p>
	 * NOTE: Please set the {@link SamlPrincipal#getRelyingPartyRegistrationId()} otherwise logout request can't be processed.
	 * The value is in the response token {@link ResponseToken} <code>samlResponse.getToken().getRelyingPartyRegistration().getRegistrationId()</code>
	 */
	SamlPrincipal extractAssertion(ResponseToken samlResponse);

}
