// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.service;

import java.util.Set;
import java.util.stream.Collectors;

import jakarta.inject.Inject;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.mgmtp.a12.uaa.authentication.principal.PrincipalFactory;
import com.mgmtp.a12.uaa.example.entity.User;
import com.mgmtp.a12.uaa.example.principal.PrincipalMetadata;
import com.mgmtp.a12.uaa.example.repository.UserRepository;

public class CustomUserDetailsService implements UserDetailsService {

	@Inject
	private UserRepository userRepository;
	@Inject
	private PrincipalFactory userFactory;

	public CustomUserDetailsService() {
		super();
	}

	@Override
	public UserDetails loadUserByUsername(final String username) {
		User user = userRepository.findByUsername(username);
		if (user == null) {
			throw new UsernameNotFoundException(username);
		}
		Set<GrantedAuthority> grantedAuthorities = user.getPrivileges().stream()
			.map(privileges -> new SimpleGrantedAuthority(privileges.getName()))
			.collect(Collectors.toSet());
		PrincipalMetadata userMetadata = new PrincipalMetadata(user.getNationality());
		return userFactory.createPrincipal(username, "***", grantedAuthorities, userMetadata);
	}
}
