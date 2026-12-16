// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.certificate;

import java.security.cert.X509Certificate;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.userdetails.UserDetails;

public interface CertificateConverter extends Converter<X509Certificate, UserDetails> {
}
