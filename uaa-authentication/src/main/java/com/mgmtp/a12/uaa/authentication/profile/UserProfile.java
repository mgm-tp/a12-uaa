// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.profile;

/**
 * Response of the {@code userProfile} endpoint, the default data source of {@code uaa-profile-client}. Built fresh per
 * request and handed to every {@link UserProfileCustomizer}.
 */
public class UserProfile {

	private Object user;
	private ProfileMetadata metadata;

	public UserProfile(Object user, ProfileMetadata metadata) {
		this.user = user;
		this.metadata = metadata;
	}

	/**
	 * @return the current user, by default the same object the {@code currentUser} endpoint returns; with the principal
	 *         extension it carries the roles with their access rights, and the {@code additionalProperties} where a
	 *         project puts its own profile data
	 */
	public Object getUser() {
		return user;
	}

	public void setUser(Object user) {
		this.user = user;
	}

	/**
	 * @return how the client presents the profile
	 */
	public ProfileMetadata getMetadata() {
		return metadata;
	}

	public void setMetadata(ProfileMetadata metadata) {
		this.metadata = metadata;
	}

	@Override
	public String toString() {
		return "UserProfile{user=" + user + ", metadata=" + metadata + '}';
	}
}
