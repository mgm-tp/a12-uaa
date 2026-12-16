// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.anonymous;

import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * Create `anonymous` principal 
 *
 */
public interface AnonymousPrincipalAdapter {

	String USERNAME_ANONYMOUS = "anonymous";

	UserDetails createPrincipal(Collection<? extends GrantedAuthority> authorities);

}
