// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.profile;

/**
 * Adjusts the response of the {@code userProfile} endpoint, e.g. replaces the user with one that carries the project's
 * own data, or changes the metadata for some users. Every bean of this type runs on each request, in {@link org.springframework.core.annotation.Order} order,
 * and sees the changes of the ones before.
 *
 * <pre>
 * &#64;Bean
 * UserProfileCustomizer readOnlyForExternals() {
 * 	return profile -&gt; {
 * 		if (SecurityContextHolder.getContext().getAuthentication().getName().startsWith("ext-")) {
 * 			profile.getMetadata().getEditMode().put(AuthenticationType.LOCAL, ProfileMetadata.EditMode.READ_ONLY);
 * 		}
 * 	};
 * }
 * </pre>
 */
@FunctionalInterface
public interface UserProfileCustomizer {

	/**
	 * @param profile the response being built; change it in place. The authenticated user of the request is in the
	 *            {@code SecurityContextHolder}.
	 */
	void customize(UserProfile profile);
}
