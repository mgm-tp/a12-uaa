// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.certificate.internal;

import java.io.IOException;
import java.io.InputStream;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import com.mgmtp.a12.uaa.authentication.certificate.CertificateConverter;
import com.mgmtp.a12.uaa.authentication.principal.UAAPrincipal;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class CertificateAuthenticationProviderTest {

	private DefaultResourceLoader resourceLoader = new DefaultResourceLoader();

	@Mock
	private CertificateConverter CertificateConverter;

	private CertificateAuthenticationProvider CertificateAuthenticationProvider;

	@BeforeEach
	void setUp() {
		UAAPrincipal<?> userDetail = new UAAPrincipal<>("admin", "*****", convertAuthorities("Admin;Manager"));
		Mockito.when(CertificateConverter.convert(Mockito.any())).thenReturn(userDetail);
	}

	@Test
	public void authenticationSuccess() throws Exception {
		UAAPrincipal<?> principal = callAuthenticationProviderAndGetUser("classpath:/certificate/client.crt");
		Assertions.assertNotNull(principal);
		Assertions.assertEquals("admin", principal.getUsername());
	}

	private Authentication callAuthenticationProvider(String certificateRef) throws Exception {
		CertificateAuthenticationProvider =
			new CertificateAuthenticationProvider(CertificateConverter, Optional.empty());
		X509Certificate certificate = (X509Certificate) CertificateFactory.getInstance("X.509").generateCertificate(loadResourceContent(certificateRef));
		return CertificateAuthenticationProvider.authenticate(new CertificateAuthenticationToken(certificate));
	}

	private UAAPrincipal<?> callAuthenticationProviderAndGetUser(String certificateRef) throws Exception {
		Authentication authenticatedToken = callAuthenticationProvider(certificateRef);
		if (authenticatedToken != null)
			return (UAAPrincipal<?>) authenticatedToken.getPrincipal();
		return null;
	}

	private InputStream loadResourceContent(String resourceRef) throws IOException {
		return resourceLoader.getResource(resourceRef).getInputStream();
	}

	private Set<GrantedAuthority> convertAuthorities(String roles) {
		return Arrays.asList(roles.split(";")).stream()
			.map(roleName -> new SimpleGrantedAuthority(roleName))
			.collect(Collectors.toSet());
	}

}
