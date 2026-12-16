// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal;

/**
 * Extract a property from IDP payload.
 *
 * @param <T> Data object from IDP
 */
public interface PropertyExtractor<T> {

	public String extractProperty(AbstractExtendedPrincipal<?> user, T payload, String propertyName);

}
