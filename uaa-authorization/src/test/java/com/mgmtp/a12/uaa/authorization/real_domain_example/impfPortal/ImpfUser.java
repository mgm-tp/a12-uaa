// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.real_domain_example.impfPortal;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import com.mgmtp.a12.uaa.authorization.internal.UAAUserDetails;

public class ImpfUser extends UAAUserDetails {

	private String username;

	private String region;

	private Collection<GrantedAuthority> authorities = new LinkedList<>();

	public ImpfUser(String username, List<String> authorities) {
		super();
		this.username = username;
		this.authorities = authorities.stream()
			.map(authority -> new SimpleGrantedAuthority(authority))
			.collect(Collectors.toList());
	}

	@Override
	public boolean isEnabled() {
		return true;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		return true;
	}

	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	@Override
	public String getUsername() {
		return username;
	}

	@Override
	public String getPassword() {
		return "NA";
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return authorities;
	}

	public List<? extends GrantedAuthority> getRoles() {
		return new LinkedList<>(getAuthorities());
	}

	public String getRegion() {
		return region;
	}

	public void setRegion(String region) {
		this.region = region;
	}

}
