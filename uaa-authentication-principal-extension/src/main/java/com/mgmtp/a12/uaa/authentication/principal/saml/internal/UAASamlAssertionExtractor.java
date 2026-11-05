/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 *
 * Copyright (c) 2012-2026 mgm technology partners GmbH
 *
 * Dual License
 * ------------
 * This source file is part of the mgm A12 Platform and available under
 * a choice of two different licenses:
 *
 * 1. Open-Source License – EUPL v1.2
 *    You may redistribute and/or modify this file under the terms of the
 *    European Union Public License, version 1.2 - see https://eupl.eu/.
 *
 * 2. Commercial License
 *    Alternatively, you may obtain a commercial license from
 *    mgm technology partners GmbH, that permits use of this software
 *    under different terms (including support and maintenance services).
 *
 *    Please contact a12-license@mgm-tp.com for more information.
 *
 * You must select and comply with exactly one of the above license options.
 *
 * Warranty Disclaimer (applies to either option)
 * ----------------------------------------------
 * THIS SOFTWARE IS PROVIDED “AS IS” AND WITHOUT WARRANTY OF ANY KIND,
 * WHETHER EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES
 * OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NON-INFRINGEMENT, EXCEPT WHERE SUCH DISCLAIMERS ARE HELD TO BE
 * LEGALLY INVALID. SEE THE RESPECTIVE LICENSE TEXT FOR DETAILS.
 */
package com.mgmtp.a12.uaa.authentication.principal.saml.internal;

import java.util.Collection;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;

import jakarta.inject.Inject;

import org.opensaml.saml.saml2.core.Assertion;
import org.opensaml.saml.saml2.core.Issuer;
import org.opensaml.saml.saml2.core.NameID;
import org.opensaml.saml.saml2.core.Response;
import org.opensaml.saml.saml2.core.Subject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.saml2.provider.service.authentication.OpenSaml5AuthenticationProvider.ResponseToken;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;

import com.mgmtp.a12.uaa.authentication.principal.AbstractExtendedPrincipal;
import com.mgmtp.a12.uaa.authentication.principal.PrincipalProcessor;
import com.mgmtp.a12.uaa.authentication.saml.SamlAssertionExtractor;
import com.mgmtp.a12.uaa.authentication.saml.SamlAssertionUtils;
import com.mgmtp.a12.uaa.authentication.saml.SamlGrantedAuthorityConverter;
import com.mgmtp.a12.uaa.authentication.saml.SamlPrincipal;

public class UAASamlAssertionExtractor implements SamlAssertionExtractor {

	private static final Logger LOGGER = LoggerFactory.getLogger(UAASamlAssertionExtractor.class);

	@Inject
	private SamlGrantedAuthorityConverter authoritiesConverter;
	@Inject
	private PrincipalProcessor principalProcessor;

	private String userNameProperty;

	public UAASamlAssertionExtractor(String userNameProperty) {
		this.userNameProperty = userNameProperty;
	}

	@Override
	public SamlPrincipal extractAssertion(ResponseToken samlResponse) {
		Response response = samlResponse.getResponse();
		Assertion assertion = CollectionUtils.firstElement(response.getAssertions());

		Optional<String> userName = AssertionUtils.findAttribute(response, userNameProperty);

		String user = userName.orElseThrow(() -> {
			LOGGER.warn("Missing the configured user name attribute [{}] in the SAML response with id [{}] from the issuer [{}]"
				+ " for the subject NameID [{}]. The assertion carries the attribute(s) {}",
				userNameProperty, response.getID(), issuerOf(response), nameIdOf(assertion), attributeNamesOf(assertion));
			return new UsernameNotFoundException("Missing USERID in SAML response. Please create a respective mapper");
		});
		Collection<GrantedAuthority> authorities = authoritiesConverter.convert(assertion);
		AbstractExtendedPrincipal<?> principal = principalProcessor.createPrincipal(user, authorities, response);
		principal.setRelayingPartyRegistration(samlResponse.getToken().getRelyingPartyRegistration().getRegistrationId());
		//disabled due to compatibility
		Assert.isInstanceOf(SamlPrincipal.class, principal,
			"For SAML authentication the user object must implement the [SamlPrincipal] not only [UserDetails]. Please add the type to the user object");
		return  (SamlPrincipal) principal;
	}

	private static String issuerOf(Response response) {
		return Optional.ofNullable(response.getIssuer())
			.map(Issuer::getValue)
			.orElse(null);
	}

	private static String nameIdOf(Assertion assertion) {
		return Optional.ofNullable(assertion)
			.map(Assertion::getSubject)
			.map(Subject::getNameID)
			.map(NameID::getValue)
			.orElse(null);
	}

	private static Set<String> attributeNamesOf(Assertion assertion) {
		return assertion == null ? Collections.emptySet() : SamlAssertionUtils.getAssertionAttributes(assertion).keySet();
	}

}
