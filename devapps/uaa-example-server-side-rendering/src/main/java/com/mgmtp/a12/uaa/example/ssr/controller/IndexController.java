// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.ssr.controller;

import java.io.IOException;
import java.util.Optional;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.oauth.client.UaaOauth2ClientAuthenticationToken;

import static org.springframework.security.oauth2.client.web.reactive.function.client.ServerOAuth2AuthorizedClientExchangeFilterFunction.clientRegistrationId;

@RestController
@ConditionalOnAuthentication(AuthenticationType.OAUTH2_CLIENT)
public class IndexController {

	@Autowired(required = false)
	private OAuth2AuthorizedClientService authorizedClientService;

	@Autowired(required = false)
	private WebClient webClient;

	@Value("${mgmtp.a12.uaa.example.dev.app.url:}")
	private Optional<String> depAppEndpoint;

	@GetMapping("/")
	public String index() {
		return "Welcome to Server Side Rendering (Oauth2 client mode)";
	}

	@RequestMapping("/callback")
	public void callback(HttpServletResponse response) throws IOException {
		response.sendRedirect("/");
	}

	@RequestMapping("/callDevAppExampleEndPoint")
	public String fetchDataFromDevAppServer() throws Exception {
		if (this.webClient == null) {
			throw new Exception("Webclient only available via mgmtp.a12.uaa.authentication.types=OAUTH2_CLIENT or please create your own WebClient");
		}
		UaaOauth2ClientAuthenticationToken uaaOauth2ClientAuthenticationToken =
			(UaaOauth2ClientAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();
		OAuth2AuthorizedClient oAuth2AuthorizedClient = authorizedClientService
			.loadAuthorizedClient(uaaOauth2ClientAuthenticationToken.getAuthorizedClientRegistrationId(), uaaOauth2ClientAuthenticationToken
				.getoAuth2UserPrincipal().getName());

		String data = this.webClient
			.get()
			.uri(depAppEndpoint.get())
			.header(HttpHeaders.AUTHORIZATION, "Bearer " + oAuth2AuthorizedClient.getAccessToken().getTokenValue())
			.header(HttpHeaders.USER_AGENT, "Auth2 Client")
			.attributes(clientRegistrationId("uaa-auth-client"))
			.retrieve()
			.bodyToMono(String.class)
			.block();
		return data;
	}
}
