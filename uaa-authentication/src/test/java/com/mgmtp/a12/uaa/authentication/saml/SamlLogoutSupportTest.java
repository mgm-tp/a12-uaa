// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.saml;

import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.saml2.provider.service.authentication.logout.Saml2LogoutRequest;
import org.springframework.security.saml2.provider.service.registration.RelyingPartyRegistration;

import com.mgmtp.a12.uaa.authentication.internal.TokenType;
import com.mgmtp.a12.uaa.authentication.jwt.internal.JwtTokenGenerator;
import com.mgmtp.a12.uaa.authentication.principal.UAAPrincipal;
import com.mgmtp.a12.uaa.authentication.utils.UserDataCreator;
import com.mgmtp.a12.uaa.authentication.utils.UserDataCreator.TestExtendedData;

public class SamlLogoutSupportTest {

	private UaaSaml2LogoutRequestRepository saml2LogoutRequestRepository;
	private JwtTokenGenerator jwtTokenGenerator;

	public SamlLogoutSupportTest(UaaSaml2LogoutRequestRepository saml2LogoutRequestRepository, JwtTokenGenerator jwtTokenGenerator) {
		this.saml2LogoutRequestRepository = saml2LogoutRequestRepository;
		this.jwtTokenGenerator = jwtTokenGenerator;
	}

	Saml2LogoutRequest saveLogoutRequest(String relayState) {
		Saml2LogoutRequest request = createRequest(relayState);

		MockHttpServletRequest httpRequest = new MockHttpServletRequest();
		UAAPrincipal<TestExtendedData> user = UserDataCreator.createUser("test", "N/A");
		httpRequest.addHeader("Authorization", TokenType.UAABEARER.name() + " " + jwtTokenGenerator.generateToken(user).getToken());
		MockHttpServletResponse httpResponse = new MockHttpServletResponse();

		saml2LogoutRequestRepository.saveLogoutRequest(request, httpRequest, httpResponse);
		return request;
	}

	Saml2LogoutRequest createRequest(String relaySaate) {
		RelyingPartyRegistration relyingPartyRegistration =
			RelyingPartyRegistration.withRegistrationId("uaa").entityId("id")
				.assertingPartyMetadata(t -> {
					t.entityId("assertinId");
					t.singleSignOnServiceLocation("SSO_Location");
				})
				.build();
		return Saml2LogoutRequest.withRelyingPartyRegistration(relyingPartyRegistration)
			.id("test")
			.samlRequest("ABC")
			.location("testLocation")
			.relayState(relaySaate)
			.build();
	}

	LogoutRequestData findData(String relayState) {
		return saml2LogoutRequestRepository.loadAll().stream()
			.filter(data -> data.getLogoutRequest().getRelayState().equals(relayState))
			.findFirst().get();
	}

}
