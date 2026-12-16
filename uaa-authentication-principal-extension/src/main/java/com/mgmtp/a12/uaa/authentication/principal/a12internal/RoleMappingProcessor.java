// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal.a12internal;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import jakarta.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.GenericTypeResolver;
import org.springframework.security.core.GrantedAuthority;

import com.mgmtp.a12.uaa.authentication.internal.LambdaUtils;
import com.mgmtp.a12.uaa.authentication.principal.AbstractExtendedPrincipal;
import com.mgmtp.a12.uaa.authentication.principal.AccessRight;
import com.mgmtp.a12.uaa.authentication.principal.PrincipalFactory;
import com.mgmtp.a12.uaa.authentication.principal.Role;
import com.mgmtp.a12.uaa.authentication.principal.RoleDefinition;
import com.mgmtp.a12.uaa.authentication.principal.RoleMappingDataHolder;
import com.mgmtp.a12.uaa.authentication.principal.RoleMappingLoader;

public class RoleMappingProcessor {

	private static final Logger LOGGER = LoggerFactory.getLogger(RoleMappingProcessor.class);

	@Inject
	private Optional<List<RoleMappingLoader<?>>> roleMappingLoaders;
	@Inject
	private PrincipalFactory userFactory;

	public <T> AbstractExtendedPrincipal<?> populateRightsFromSource(AbstractExtendedPrincipal<?> user, T payload) {
		Optional<RoleMappingDataHolder> roleMappingDataHolder = processRoleMapping(payload);
		Collection<GrantedAuthority> originalAuthorities = user.getAuthorities();
		Collection<GrantedAuthority> mappedRoles = roleMappingDataHolder.map(holder -> getMappedRoles(originalAuthorities, holder)).orElse(originalAuthorities);
		return userFactory.createPrincipal(user.getUsername(), user.getPassword(), mappedRoles, user.getExtendedPrincipalData());
	}

	public void updateMappingData(String data) {
		roleMappingLoaders.orElse(Collections.emptyList()).stream()
			.forEach(LambdaUtils.uncheckedConsumerWithNoException(loader -> loader.updateData(data)));
	}

	private <T> Optional<RoleMappingDataHolder> processRoleMapping(T payload) {
		return roleMappingLoaders.orElse(Collections.emptyList()).stream()
			.filter(obj -> payload != null)
			.filter(roleMappingLoader -> GenericTypeResolver.resolveTypeArgument(roleMappingLoader.getClass(), RoleMappingLoader.class) != null)
			.filter(roleMappingLoader -> GenericTypeResolver.resolveTypeArgument(roleMappingLoader.getClass(), RoleMappingLoader.class)
				.isAssignableFrom(payload.getClass()))
			.map(roleMappingLoader -> callLoader(roleMappingLoader, payload))
			.filter(Objects::nonNull)
			.findFirst();
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	private <T> RoleMappingDataHolder callLoader(RoleMappingLoader loader, T payLoad) {
		return loader.loadData(payLoad);
	}

	private Collection<GrantedAuthority> getMappedRoles(Collection<GrantedAuthority> authorities, RoleMappingDataHolder roleMappingDataHolder) {
		return authorities.stream()
			.map(authority -> {
				Role role = Role.builderFrom(authority).build();
				RoleDefinition roleMapping = roleMappingDataHolder.getRoleByName(role.getAuthority());
				if (roleMapping == null) {
					LOGGER.warn("The role [{}] has no mapping in role mapping. No access rights will be filled", role.getAuthority());
					return null;
				}
				roleMapping.getAccessRights().stream()
					.forEach(accessRight -> role.addAccessRight(new AccessRight.Builder(accessRight).build()));
				return role;
			})
			.filter(Objects::nonNull)
			.collect(Collectors.toList());
	}
}
