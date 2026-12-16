// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal.saml.internal;

import org.opensaml.saml.saml2.core.Response;

import com.mgmtp.a12.uaa.authentication.principal.AbstractExtendedPrincipal;
import com.mgmtp.a12.uaa.authentication.principal.PropertyExtractor;

public class AssertionTokenPropertyExtractor implements PropertyExtractor<Response> {

	@Override
	public String extractProperty(AbstractExtendedPrincipal<?> user, Response payload, String propertyName) {
		return AssertionUtils.findAttribute(payload, propertyName).orElse(null);
	}

}
