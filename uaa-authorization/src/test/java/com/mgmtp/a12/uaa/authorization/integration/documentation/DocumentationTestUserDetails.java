// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.integration.documentation;

import java.util.Arrays;
import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import com.mgmtp.a12.uaa.authorization.internal.UAAUserDetails;

public class DocumentationTestUserDetails extends UAAUserDetails {

	private String userName;
	private String nationality = "Angel";
	private Collection<GrantedAuthority> grantedAuthorities;

	public DocumentationTestUserDetails(String userName) {
		this.userName = userName;
		if (!userName.equals("docAdmin")) {
			nationality = "Hell";
		}
		if (userName.equals("docAdmin")) {
			grantedAuthorities = Arrays.asList(new SimpleGrantedAuthority("Admin"));
		}
		if (userName.equals("docGuest")) {
			grantedAuthorities = Arrays.asList(new SimpleGrantedAuthority("Guest"));
		}
		if (userName.equals("docAnonymous")) {
			grantedAuthorities = Arrays.asList(new SimpleGrantedAuthority("Anonymous"));
		}
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return grantedAuthorities;
	}

	@Override
	public String getPassword() {
		return null;
	}

	@Override
	public String getUsername() {
		return userName;
	}

	@Override
	public boolean isAccountNonExpired() {
		return false;
	}

	@Override
	public boolean isAccountNonLocked() {
		return false;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return false;
	}

	@Override
	public boolean isEnabled() {
		return true;
	}

	public String getNationality() {
		return nationality;
	}

}
