// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.saml;

import java.util.List;

import org.opensaml.saml.saml2.core.AuthnRequest;

/**
 * Generates application specific {@link RequestExtension} data which are stored in {@link AuthnRequest} for login request.
 *
 */
public interface RequestExtensionsDataGenerator {

	public List<RequestExtension> generateExtensionData();

}
