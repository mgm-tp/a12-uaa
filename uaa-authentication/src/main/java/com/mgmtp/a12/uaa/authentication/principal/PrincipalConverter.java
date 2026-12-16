// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal;

import org.springframework.security.core.userdetails.UserDetails;

/**
 * Converts principal into a structure which will be serialized in the response. Main usage is when you Login into local IDP or get user details.
 *
 * @param <T> output object
 */
public interface PrincipalConverter<T extends UserDetails, V extends ExternalPrincipal> {

	V convertPrincipal(T user);

}
