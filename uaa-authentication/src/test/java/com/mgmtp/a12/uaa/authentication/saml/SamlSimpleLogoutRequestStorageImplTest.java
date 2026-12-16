// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.saml;

import java.time.Instant;
import java.util.Collection;
import java.util.Optional;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.saml2.core.Saml2ParameterNames;
import org.springframework.security.saml2.provider.service.authentication.logout.Saml2LogoutRequest;

import com.mgmtp.a12.uaa.authentication.internal.AuthenticationTokenLocator;
import com.mgmtp.a12.uaa.authentication.jwt.JwtTokenData;
import com.mgmtp.a12.uaa.authentication.jwt.internal.JwtTokenGenerator;
import com.mgmtp.a12.uaa.authentication.jwt.internal.JwtTokenVerifier;
import com.mgmtp.a12.uaa.authentication.saml.internal.SimpleSamlLogoutRequestRepository;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class SamlSimpleLogoutRequestStorageImplTest {

	@InjectMocks
	private SimpleSamlLogoutRequestRepository simpleSamlLogoutRequestRepository;
	@Mock
	private AuthenticationTokenLocator tokenLocator;
	@Mock
	private JwtTokenGenerator jwtTokenGenerator;

	@Mock
	private JwtTokenVerifier jwtTokenVerifier;

	private SamlLogoutSupportTest samlLogoutSupport;

	@BeforeEach
	public void init() {
		Mockito.when(tokenLocator.locateToken(Mockito.any())).thenReturn(Optional.of("XYZ"));
		JwtTokenData jwtTokenData = new JwtTokenData.Builder("user")
			.withIssuedTime(Instant.now())
			.withExpirationSeconds(60)
			.withTokenRenewThresholdInSeconds(15)
			.build();
		Mockito.when(jwtTokenGenerator.generateToken(Mockito.any())).thenReturn(jwtTokenData);
		Mockito.when(jwtTokenVerifier.unpackToken(Mockito.anyString())).thenReturn(jwtTokenData);
		samlLogoutSupport = new SamlLogoutSupportTest(simpleSamlLogoutRequestRepository, jwtTokenGenerator);
	}

	@AfterAll
	public void cleanUp() throws IllegalArgumentException, IllegalAccessException {
		//we have to clear because static field is shared between tests
		simpleSamlLogoutRequestRepository.loadAll().stream()
			.forEach(simpleSamlLogoutRequestRepository::delete);
	}

	@Test
	public void saveRequest() {
		String relayState = "relayState_007";
		Saml2LogoutRequest request = samlLogoutSupport.saveLogoutRequest(relayState);

		MockHttpServletRequest httpRequest = new MockHttpServletRequest();
		httpRequest.addParameter(Saml2ParameterNames.RELAY_STATE, relayState);
		Saml2LogoutRequest loadedRequest = simpleSamlLogoutRequestRepository.loadLogoutRequest(httpRequest);

		Assertions.assertEquals(request, loadedRequest);
	}

	@Test
	public void loadEmpty() {
		MockHttpServletRequest httpRequest = new MockHttpServletRequest();
		httpRequest.addParameter(Saml2ParameterNames.RELAY_STATE, "NA");

		Saml2LogoutRequest request = simpleSamlLogoutRequestRepository.loadLogoutRequest(httpRequest);

		Assertions.assertNull(request);
	}

	@Test
	public void deleteRequest() {
		String relayState = "relayState_001";
		samlLogoutSupport.saveLogoutRequest(relayState);

		simpleSamlLogoutRequestRepository.delete(samlLogoutSupport.findData(relayState));

		MockHttpServletRequest httpRequest = new MockHttpServletRequest();
		httpRequest.addParameter(Saml2ParameterNames.RELAY_STATE, relayState);
		Saml2LogoutRequest loadedRequest = simpleSamlLogoutRequestRepository.loadLogoutRequest(httpRequest);

		Assertions.assertNull(loadedRequest);
	}

	@Test
	public void removeRequest() {
		String relayState = "relayState_002";
		Saml2LogoutRequest request = samlLogoutSupport.saveLogoutRequest(relayState);

		MockHttpServletRequest httpRequest = new MockHttpServletRequest();
		httpRequest.addParameter(Saml2ParameterNames.RELAY_STATE, relayState);
		MockHttpServletResponse httpResponse = new MockHttpServletResponse();

		Saml2LogoutRequest loadedRequest = simpleSamlLogoutRequestRepository.loadLogoutRequest(httpRequest);

		simpleSamlLogoutRequestRepository.removeLogoutRequest(httpRequest, httpResponse);

		Assertions.assertEquals(request, loadedRequest);
	}

	@Test
	public void removeRequestAndgetToken() {
		String relayState = "relayState_003";
		samlLogoutSupport.saveLogoutRequest(relayState);

		MockHttpServletRequest httpRequest = new MockHttpServletRequest();
		httpRequest.addParameter(Saml2ParameterNames.RELAY_STATE, relayState);
		MockHttpServletResponse httpResponse = new MockHttpServletResponse();

		simpleSamlLogoutRequestRepository.removeLogoutRequestAndGetToken(httpRequest, httpResponse);

		Saml2LogoutRequest loadedRequest = simpleSamlLogoutRequestRepository.loadLogoutRequest(httpRequest);

		Assertions.assertNull(loadedRequest);
	}

	@Test
	public void loadExpired_Empty() {
		String relayState = "relayState_004";
		samlLogoutSupport.saveLogoutRequest(relayState);

		Collection<LogoutRequestData> allData = simpleSamlLogoutRequestRepository.loadAll();
		Assertions.assertTrue(allData.size() > 0);
	}
}
