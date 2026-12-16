// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.authentication.saml.principal_extension;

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
import com.mgmtp.a12.uaa.authentication.principal.PrincipalFactory;
import com.mgmtp.a12.uaa.authentication.saml.SamlAssertionExtractor;
import com.mgmtp.a12.uaa.authentication.saml.SamlAssertionUtils;
import com.mgmtp.a12.uaa.authentication.saml.SamlGrantedAuthorityConverter;
import com.mgmtp.a12.uaa.authentication.saml.SamlPrincipal;
import com.mgmtp.a12.uaa.example.principal.PrincipalMetadata;
import com.mgmtp.a12.uaa.example.principal.extension.ExtendedPrincipal;

@Component
@ConditionalOnAuthentication(AuthenticationType.SAML)
@Profile("principal & !uaa_saml_custom_metadata")
public class ExtendedSamlAssertionExtractor implements SamlAssertionExtractor {

	@Inject
	Optional<SamlGrantedAuthorityConverter> samlGrantedAuthorityConverter;
	@Inject
	private PrincipalFactory userFactory;

	@Override
	public SamlPrincipal extractAssertion(ResponseToken samlResponse) {
		Response response = samlResponse.getResponse();
		Assertion assertion = CollectionUtils.firstElement(response.getAssertions());
		Map<String, List<Object>> attributes = SamlAssertionUtils.getAssertionAttributes(assertion);
		String userName = SamlAssertionUtils.getAttributeValue(attributes, "UserID", String.class).get();
		//depending on config nationality is overwritten  by persistent user thus makes no sense here - made it optional
		String nationality = SamlAssertionUtils.getAttributeValue(attributes, "nationality", String.class).orElse("NONE");
		Collection<GrantedAuthority> grantedAuthorities = samlGrantedAuthorityConverter.get().convert(assertion);
		PrincipalMetadata userMetadata = new PrincipalMetadata(nationality);

		ExtendedPrincipal principal = userFactory.createPrincipal(userName, "***", grantedAuthorities, userMetadata);
		principal.setNationality(nationality);
		principal.setRelayingPartyRegistration(samlResponse.getToken().getRelyingPartyRegistration().getRegistrationId());
		return principal;
	}

}
