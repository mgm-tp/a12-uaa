// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.local;

import org.springframework.security.core.userdetails.UserDetails;

/**
 * Provide a hook for application which store user data locally. It's responsible to validate the credentials and return user principal object.
 * <p>
 * If the credentials are not valid throw an exception.
 * 
 * @param <T> user principal used by the application
 */
public interface LocalAuthenticationService<T extends UserDetails> {

	public T authenticate(String userName, String rawPassword);

}
