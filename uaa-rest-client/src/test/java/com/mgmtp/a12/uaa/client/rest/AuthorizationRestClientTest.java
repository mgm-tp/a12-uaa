// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import com.mgmtp.a12.connector.rest.RestGetConnector;
import com.mgmtp.a12.connector.rest.RestServerResponse;

@ExtendWith(MockitoExtension.class)
public class AuthorizationRestClientTest {

	private AuthorizationRestClient authorizationRestClient;
	@Mock
	private RestGetConnector getConnector;

	@BeforeEach
	void setUp() {
		authorizationRestClient = new AuthorizationRestClient("http://localhost:8080", getConnector);
	}

	@Test
	void reloadRulesTest() {
		RestServerResponse restServerResponse = new RestServerResponse(ResponseEntity.ok().body("rules"));
		Mockito.when(getConnector.callServer(Mockito.anyString(), Mockito.any(), Mockito.any())).thenReturn(restServerResponse);

		String reloadRules = authorizationRestClient.reloadRules();

		Assertions.assertEquals("rules", reloadRules);
	}

}