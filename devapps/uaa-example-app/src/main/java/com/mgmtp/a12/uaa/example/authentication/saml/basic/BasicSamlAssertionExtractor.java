// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.authentication.saml.basic;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import jakarta.inject.Inject;

import org.opensaml.saml.saml2.core.Assertion;
import org.opensaml.saml.saml2.core.Response;
import org.springframework.context.annotation.Profile;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.saml2.provider.service.authentication.OpenSaml5AuthenticationProvider.ResponseToken;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.local.UAAExtendedPrincipalDataLoader;
import com.mgmtp.a12.uaa.authentication.saml.SamlAssertionExtractor;
import com.mgmtp.a12.uaa.authentication.saml.SamlAssertionUtils;
import com.mgmtp.a12.uaa.authentication.saml.SamlGrantedAuthorityConverter;
import com.mgmtp.a12.uaa.authentication.saml.SamlPrincipal;
import com.mgmtp.a12.uaa.example.principal.basic.BasicSamlPrincipal;

@Component
@Profile("!principal")
@ConditionalOnAuthentication(AuthenticationType.SAML)
public class BasicSamlAssertionExtractor implements SamlAssertionExtractor {

	@Inject
	Optional<SamlGrantedAuthorityConverter> samlGrantedAuthorityConverter;

	@Inject
	private UAAExtendedPrincipalDataLoader extendedPrincipalDataLoader;

	@Override
	public SamlPrincipal extractAssertion(ResponseToken samlResponse) {
		Response response = samlResponse.getResponse();
		Assertion assertion = CollectionUtils.firstElement(response.getAssertions());
		Map<String, List<Object>> attributes = SamlAssertionUtils.getAssertionAttributes(assertion);
		String userName = SamlAssertionUtils.getAttributeValue(attributes, "UserID", String.class).get();
		String registrationId = samlResponse.getToken().getRelyingPartyRegistration().getRegistrationId();
		Collection<GrantedAuthority> grantedAuthorities = samlGrantedAuthorityConverter.get().convert(assertion);
		BasicSamlPrincipal principal = new BasicSamlPrincipal(userName, registrationId, grantedAuthorities,
			extendedPrincipalDataLoader.loadExtendedPrincipalData(userName));
		principal.setRelayingPartyRegistration(registrationId);
		return principal;
	}

}
