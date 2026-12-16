// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.user.internal;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.beanutils.PropertyUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mgmtp.a12.uaa.authentication.principal.AbstractExtendedPrincipal;
import com.mgmtp.a12.uaa.authentication.principal.PropertyExtractor;
import com.mgmtp.a12.uaa.authentication.user.LocalUser;

public class LocalUserPropertyExtractor<T extends LocalUser> implements PropertyExtractor<T> {

	private static final Logger LOGGER = LoggerFactory.getLogger(LocalUserPropertyExtractor.class);

	@Override
	public String extractProperty(AbstractExtendedPrincipal<?> user, T payload, String propertyName) {
		try {
			Object propertyValue = PropertyUtils.getSimpleProperty(payload, propertyName);
			return Objects.toString(propertyValue);
		} catch (Exception e) {
			LOGGER.warn(
				"unable to retrieve property [{}] from a class [{}]", propertyName, Optional.ofNullable(payload).map(Object::getClass).map(Class::getName));
		}
		return null;
	}

}
