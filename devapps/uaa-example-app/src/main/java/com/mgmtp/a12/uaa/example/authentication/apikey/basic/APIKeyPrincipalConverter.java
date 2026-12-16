// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.authentication.apikey.basic;

import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import javax.annotation.Nonnull;
import javax.naming.InvalidNameException;
import javax.naming.ldap.LdapName;

import jakarta.inject.Inject;

import org.bouncycastle.asn1.ASN1Primitive;
import org.bouncycastle.cert.jcajce.JcaX509ExtensionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.apikey.APIKeyConverter;
import com.mgmtp.a12.uaa.authentication.local.UAAExtendedPrincipalDataLoader;
import com.mgmtp.a12.uaa.example.principal.basic.BasicPrincipal;

@Component
@Profile("!principal")
@Primary
@ConditionalOnAuthentication(AuthenticationType.API_KEY)
public class APIKeyPrincipalConverter implements APIKeyConverter {

	private static final Logger LOGGER = LoggerFactory.getLogger(APIKeyPrincipalConverter.class);

	private static final String COMMON_NAME = "CN"; // standard certificate attribute
	private static final String USER_ROLE = "1.2.276.128"; // our custom attribute

	@Inject
	private UAAExtendedPrincipalDataLoader extendedUserDataLoader;

	@Override
	public UserDetails convert(@Nonnull X509Certificate certificate) {
		String userNameValue = getAttributeValueFromCertificatePrincipal(certificate, COMMON_NAME);
		String roles = getAttributeValueFromCertificateExtension(certificate, USER_ROLE);

		Set<GrantedAuthority> grantedAuthorities = Arrays.asList(roles.split(",")).stream()
			.map(SimpleGrantedAuthority::new)
			.collect(Collectors.toSet());
		return new BasicPrincipal(userNameValue, "***", grantedAuthorities, extendedUserDataLoader.loadExtendedPrincipalData(userNameValue));

	}

	private String getAttributeValueFromCertificatePrincipal(X509Certificate certificate, String attributeName) {
		try {
			String subjectName = certificate.getSubjectX500Principal().getName();
			LdapName ldapName = new LdapName(subjectName);
			return ldapName.getRdns()
				.stream()
				.filter(rdn -> rdn.getType().equals(attributeName))
				.findFirst().get().getValue().toString();
		} catch (InvalidNameException e) {
			LOGGER.error("Has error when get attribute from certificate", e);
		}
		return null;
	}

	public String getAttributeValueFromCertificateExtension(X509Certificate certificate, String attributeName) {
		try {
			ASN1Primitive extensionValue = JcaX509ExtensionUtils.parseExtensionValue(certificate.getExtensionValue(attributeName));
			return extensionValue.toString();
		} catch (Exception e) {
			LOGGER.error("Has error when get attribute value from certificate extension", e);
		}
		return null;
	}
}
