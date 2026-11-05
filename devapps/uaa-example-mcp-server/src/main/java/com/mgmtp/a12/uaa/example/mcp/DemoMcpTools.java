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
package com.mgmtp.a12.uaa.example.mcp;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Demo MCP tools exposed by this server
 */
@Component
public class DemoMcpTools {

	private static final Logger LOGGER = LoggerFactory.getLogger(DemoMcpTools.class);

	private final RestClient exampleAppRestClient;

	public DemoMcpTools(@Value("${example-app.base-url:http://localhost:8080}") String exampleAppBaseUrl) {
		this.exampleAppRestClient = RestClient.builder().baseUrl(exampleAppBaseUrl).build();
	}

	@McpTool(name = "whoami", description = "Return the signed-in UAA user's identity as carried in the current OAuth2 access token "
		+ "(subject, issuer, audience, preferred username and granted authorities).")
	public Map<String, Object> whoami() {
		Optional<Jwt> jwt = JwtSupport.currentJwt();
		if (jwt.isEmpty()) {
			return Map.of("error", "No authenticated JWT principal found on this request.");
		}
		Jwt token = jwt.get();

		Map<String, Object> identity = new LinkedHashMap<>();
		identity.put("sub", token.getSubject());
		identity.put("iss", token.getIssuer() != null ? token.getIssuer().toString() : null);
		identity.put("aud", token.getAudience() != null ? token.getAudience() : List.of());
		identity.put("preferred_username", token.getClaimAsString("preferred_username"));
		identity.put("authorities", JwtSupport.currentAuthorities());
		return identity;
	}

	@McpTool(name = "list_companies", description = "List all companies known to the uaa-example-app demo REST API, calling it as the "
		+ "currently signed-in user (the caller's own bearer token is forwarded downstream).")
	public Object listCompanies() {
		Optional<Jwt> jwt = JwtSupport.currentJwt();
		if (jwt.isEmpty()) {
			return Map.of("error", "No authenticated JWT principal found on this request.");
		}
		try {
			return exampleAppRestClient.get()
				.uri("/loadAllCompanies")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt.get().getTokenValue())
				.retrieve()
				.body(List.class);
		} catch (RestClientException e) {
			LOGGER.warn("Failed to call uaa-example-app /loadAllCompanies", e);
			return Map.of("error", "Failed to reach uaa-example-app: " + e.getMessage());
		}
	}
}
