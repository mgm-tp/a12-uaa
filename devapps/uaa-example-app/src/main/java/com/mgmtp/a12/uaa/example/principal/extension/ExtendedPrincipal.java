// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.principal.extension;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;

import com.mgmtp.a12.uaa.authentication.principal.AbstractExtendedPrincipal;
import com.mgmtp.a12.uaa.authentication.principal.UAAJsonSerialization;
import com.mgmtp.a12.uaa.authentication.saml.SamlPrincipal;
import com.mgmtp.a12.uaa.example.principal.PrincipalMetadata;

@UAAJsonSerialization
public class ExtendedPrincipal extends AbstractExtendedPrincipal<PrincipalMetadata> implements SamlPrincipal {

	private List<String> sessionIndexes = new ArrayList<>();

	public ExtendedPrincipal(String username, String password, Collection<? extends GrantedAuthority> authorities) {
		super(username, password, authorities);
	}

	public ExtendedPrincipal(String username, String password, Collection<? extends GrantedAuthority> authorities,
		PrincipalMetadata extendedUserData) {
		super(username, password, authorities, extendedUserData);
	}

	private String nationality;

	public String getNationality() {
		return nationality;
	}

	public void setNationality(String nationality) {
		this.nationality = nationality;
	}

	@Override
	public String getName() {
		return getUsername();
	}

	@Override
	public List<String> getSessionIndexes() {
		return sessionIndexes;
	}

	public void setSessionIndexes(List<String> sessionIndexes) {
		this.sessionIndexes = sessionIndexes;
	}

	public void addSession(String session) {
		sessionIndexes.add(session);
	}

	@Override
	public String toString() {
		return "MyUserPrincipal [nationality=" + nationality + ", toString()=" + super.toString() + "]";
	}

}
