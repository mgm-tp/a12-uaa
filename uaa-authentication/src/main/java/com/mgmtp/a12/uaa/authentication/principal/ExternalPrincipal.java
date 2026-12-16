// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal;

/**
 * All converted internal principal and return back to the user via currentUser endpoint.
 * <p>
 * Please implement this interface to make sure you have username and displayName in your response.
 * Otherwise, it will not work since it's not UAAPrincipal based user.
 * it's contract between server and client infrastructure that username and displayName are there for currentUser response
 */
public interface ExternalPrincipal {

	String getUsername();

	String getDisplayName();
}
