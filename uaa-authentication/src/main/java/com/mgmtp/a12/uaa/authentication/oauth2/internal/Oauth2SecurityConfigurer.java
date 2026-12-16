// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.oauth2.internal;

import java.util.List;
import java.util.Optional;

import jakarta.inject.Inject;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.core.env.Environment;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.introspection.OpaqueTokenIntrospector;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties;
import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.ConditionalOnOpaqueToken;
import com.mgmtp.a12.uaa.authentication.internal.ClassNameUtils;
import com.mgmtp.a12.uaa.authentication.oauth2.Oauth2ClaimsExtractor;
import com.mgmtp.a12.uaa.authentication.oauth2.Oauth2GrantedAuthorityConverter;
import com.mgmtp.a12.uaa.authentication.security.UAASecurityConfigurer;
import com.mgmtp.a12.uaa.authentication.security.internal.PathSelectiveAuthenticationEntryPoint;

@Configuration
@ConditionalOnAuthentication(AuthenticationType.OAUTH2)
public class Oauth2SecurityConfigurer extends UAASecurityConfigurer<Oauth2SecurityConfigurer> {

	@Inject
	private Optional<Oauth2ClaimsExtractor> oauth2ClaimsExtractor;
	@Inject
	private Oauth2GrantedAuthorityConverter grantedAuthorityConverter;
	@Inject
	private Optional<OpaqueTokenIntrospector> introspector;

	@Inject
	private AuthenticationProperties authenticationProperties;

	@Inject
	private Environment environment;

	@Override
	public void configureHttpSecurity(HttpSecurity http) throws Exception {
		AuthenticationProperties.Oauth2Properties.OauthDiscovery discovery =
			authenticationProperties.getOauth2().getOauthDiscovery();
		http.oauth2ResourceServer(oauth2ResourceServer -> {
			oauth2ResourceServer.jwt(jwt -> jwt.jwtAuthenticationConverter(authenticationConverter()));
			if (discovery.isEnabled()) {
				// Add authorization servers and scopes to Spring Security's native protected-resource metadata.
				oauth2ResourceServer.protectedResourceMetadata(metadata ->
					metadata.protectedResourceMetadataCustomizer(builder -> {
						if (StringUtils.isNotBlank(discovery.getResource())) {
							builder.resource(discovery.getResource());
						}
						List<String> authorizationServers = OauthDiscoverySupport.resolveAuthorizationServers(
							authenticationProperties, springIssuerUri());
						if (!authorizationServers.isEmpty()) {
							builder.authorizationServers(servers -> servers.addAll(authorizationServers));
						}
						if (CollectionUtils.isNotEmpty(discovery.getScopesSupported())) {
							builder.scopes(scopes -> scopes.addAll(discovery.getScopesSupported()));
						}
					}));
				if (CollectionUtils.isNotEmpty(discovery.getPaths())) {
					// Discovery opted in for selected paths only: emit the metadata-pointing challenge on
					// those paths, and the plain challenge (no resource_metadata) everywhere else.
					oauth2ResourceServer.authenticationEntryPoint(new PathSelectiveAuthenticationEntryPoint(
						PathSelectiveAuthenticationEntryPoint.pathMatcher(
							authenticationProperties.getContextPath(), discovery.getPaths()),
						new BearerTokenAuthenticationEntryPoint(),
						new BearerTokenNoMetadataEntryPoint()));
				}
			} else {
				// Keep the resource_metadata pointer out of the invalid-token challenge while discovery is
				// off, so the response stays as it was before the Spring Security upgrade.
				oauth2ResourceServer.authenticationEntryPoint(new BearerTokenNoMetadataEntryPoint());
			}
		});
		LOGGER.info("OAUTH2: Using Oauth2ClaimsExtractor: [{}]", ClassNameUtils.resolveShortClassName(oauth2ClaimsExtractor));
		LOGGER.info("OAUTH2: Using Oauth2GrantedAuthorityConverter: [{}]", ClassNameUtils.resolveShortClassNameFromObject(grantedAuthorityConverter));
	}

	private String springIssuerUri() {
		return environment.getProperty("spring.security.oauth2.resourceserver.jwt.issuer-uri");
	}

	@Bean
	public Converter<Jwt, Oauth2JwtAuthenticationToken> authenticationConverter() {
		return new Oauth2JwtAuthenticationTokenConverter();
	}

	@Bean
	@ConditionalOnOpaqueToken
	public JwtDecoder opaqueJwtDecoder() {
		return new OpaqueTokenDecoder(introspector.get());
	}

}
