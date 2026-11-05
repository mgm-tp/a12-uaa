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
package com.mgmtp.a12.uaa.authentication.certificate.internal;

import java.security.cert.X509Certificate;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;

import com.mgmtp.a12.uaa.authentication.certificate.CertificateConverter;
import com.mgmtp.a12.uaa.authentication.certificate.CertificateValidator;
import com.mgmtp.a12.uaa.authentication.internal.X509CertificateUtils;

public class CertificateAuthenticationProvider implements AuthenticationProvider {

	private static final Logger LOGGER = LoggerFactory.getLogger(CertificateAuthenticationProvider.class);

	private CertificateConverter certificateConverter;
	private Optional<CertificateValidator> certificateValidator;

	public CertificateAuthenticationProvider(CertificateConverter certificateConverter, Optional<CertificateValidator> certificateValidator) {
		this.certificateConverter = certificateConverter;
		this.certificateValidator = certificateValidator;
	}

	@Override
	public Authentication authenticate(Authentication authentication) throws AuthenticationException {
		CertificateAuthenticationToken authToken = (CertificateAuthenticationToken) authentication;
		X509Certificate certificate = authToken.getCertificate();

		if (certificateValidator.isPresent() && !certificateValidator.get().validate(certificate)) {
			LOGGER.warn("Validation of certificate failed by the validator [{}]."
					+ " Certificate subject [{}], issuer [{}], serial number [{}], valid from [{}] until [{}]",
				certificateValidator.get().getClass().getName(),
				X509CertificateUtils.subjectOf(certificate),
				X509CertificateUtils.issuerOf(certificate),
				X509CertificateUtils.serialNumberOf(certificate),
				X509CertificateUtils.notBeforeOf(certificate),
				X509CertificateUtils.notAfterOf(certificate));
			throw new BadCredentialsException("Validation of certificate failed");
		}

		return Optional.ofNullable(certificateConverter.convert(certificate))
			.map(userDetails -> new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities()))
			.orElse(null);
	}

	@Override
	public boolean supports(Class<?> authentication) {
		return CertificateAuthenticationToken.class.isAssignableFrom(authentication);
	}

}
