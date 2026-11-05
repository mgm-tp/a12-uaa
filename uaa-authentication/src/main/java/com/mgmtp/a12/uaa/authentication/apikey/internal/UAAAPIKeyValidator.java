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
package com.mgmtp.a12.uaa.authentication.apikey.internal;

import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.SignatureException;
import java.security.cert.CertificateException;
import java.security.cert.CertificateExpiredException;
import java.security.cert.CertificateNotYetValidException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.BadCredentialsException;

import com.mgmtp.a12.uaa.authentication.apikey.APIKeyValidator;
import com.mgmtp.a12.uaa.authentication.internal.X509CertificateUtils;

public class UAAAPIKeyValidator implements APIKeyValidator {
	private static final Logger LOGGER = LoggerFactory.getLogger(UAAAPIKeyValidator.class);

	@Override
	public boolean validate(X509Certificate certificateToVerify, List<X509Certificate> rootCAs) {
		List<String> failures = new ArrayList<>();
		int index = 0;
		for (X509Certificate serverRootCA : rootCAs) {
			int rootCAIndex = index++;
			Optional<String> rootCAFailure = validityFailure(serverRootCA);
			if (rootCAFailure.isPresent()) {
				failures.add("the rootCA at index [%d] with subject [%s] is not valid: %s"
					.formatted(rootCAIndex, X509CertificateUtils.subjectOf(serverRootCA), rootCAFailure.get()));
				continue;
			}
			Optional<String> certificateFailure = validityFailure(certificateToVerify);
			if (certificateFailure.isPresent()) {
				failures.add("the input certificate is not valid: %s".formatted(certificateFailure.get()));
				continue;
			}
			Optional<String> signatureFailure = signatureFailure(certificateToVerify, serverRootCA);
			if (signatureFailure.isEmpty()) {
				return true;
			}
			failures.add("the input certificate is not signed by the rootCA at index [%d] with subject [%s]: %s"
				.formatted(rootCAIndex, X509CertificateUtils.subjectOf(serverRootCA), signatureFailure.get()));
		}
		LOGGER.warn("Certificate validation fails for the certificate with subject [{}], issuer [{}] and serial number [{}]."
			+ " Tried [{}] rootCA(s), the failures are {}",
			X509CertificateUtils.subjectOf(certificateToVerify),
			X509CertificateUtils.issuerOf(certificateToVerify),
			X509CertificateUtils.serialNumberOf(certificateToVerify),
			rootCAs.size(),
			failures);
		throw new BadCredentialsException("Certificate validation fails");
	}

	/**
	 * @return the reason why the certificate is not valid, or an empty optional when it is valid
	 */
	private Optional<String> validityFailure(X509Certificate certificate) {
		if (certificate == null) {
			return Optional.of("the certificate is missing");
		}
		try {
			certificate.checkValidity();
		} catch (CertificateExpiredException e) {
			LOGGER.debug("Certificate expired", e);
			return Optional.of("the certificate expired on [%s]".formatted(certificate.getNotAfter()));
		} catch (CertificateNotYetValidException e) {
			LOGGER.debug("Certificate not yet valid", e);
			return Optional.of("the certificate is not valid before [%s]".formatted(certificate.getNotBefore()));
		}
		return Optional.empty();
	}

	/**
	 * @return the reason why the signature check failed, or an empty optional when the signature is correct
	 */
	private Optional<String> signatureFailure(X509Certificate clientCertificate, X509Certificate rootCA) {
		try {
			clientCertificate.verify(rootCA.getPublicKey());
		} catch (CertificateException | NoSuchAlgorithmException |
				 InvalidKeyException | NoSuchProviderException |
				 SignatureException e) {
			LOGGER.debug("The input certificate has invalid signature", e);
			return Optional.of("%s: %s".formatted(e.getClass().getSimpleName(), e.getMessage()));
		}
		return Optional.empty();
	}

}
