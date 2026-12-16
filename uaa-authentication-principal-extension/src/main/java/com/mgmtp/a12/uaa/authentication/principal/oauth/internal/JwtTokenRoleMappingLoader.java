// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal.oauth.internal;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.jwt.Jwt;

import com.mgmtp.a12.uaa.authentication.principal.RoleDefinition;
import com.mgmtp.a12.uaa.authentication.principal.RoleMappingDataHolder;
import com.mgmtp.a12.uaa.authentication.principal.RoleMappingLoader;
import com.mgmtp.a12.uaa.authentication.principal.UnableToUpdateMappingException;

public class JwtTokenRoleMappingLoader implements RoleMappingLoader<Jwt> {
	private static final String ROLE_SEPARATOR = ":";
	private static final String RIGHT_SEPARATOR = ",";
	private static final String ITEM_SEPARATOR = ";";

	private static final Logger LOGGER = LoggerFactory.getLogger(JwtTokenRoleMappingLoader.class);

	private final String accessRightsName;

	public JwtTokenRoleMappingLoader(String accessRightsName) {
		this.accessRightsName = accessRightsName;
	}

	@Override
	public RoleMappingDataHolder loadData(Jwt payload) {
		String accessRightsMapping = payload.getClaimAsString(accessRightsName);
		if (accessRightsMapping == null) {
			LOGGER.warn("No access rights in the JWT token under key [{}]", accessRightsName);
			return null;
		}
		List<RoleDefinition> roles = Arrays.stream(accessRightsMapping.split(ITEM_SEPARATOR))
			.map(item -> {
				String[] itemSplit = item.split(ROLE_SEPARATOR);
				if (itemSplit.length != 2) {
					throw new RuntimeException("Unable to convert item [%s] into 'ROLE:RIGHT(s)'".formatted(item));
				}
				RoleDefinition roleDef = new RoleDefinition(itemSplit[0]);
				Arrays.asList(itemSplit[1].split(RIGHT_SEPARATOR)).forEach(roleDef::addAccessRight);
				return roleDef;
			}).collect(Collectors.toList());

		return new RoleMappingDataHolder().setRoles(roles);
	}

	@Override
	public RoleMappingDataHolder updateData(String data) throws UnableToUpdateMappingException {
		LOGGER.debug("The Role Mapping Data Holder cannot be updated as it is loaded from the JWT token");
		throw new UnableToUpdateMappingException("Data are loaded from JWT token");
	}
}
