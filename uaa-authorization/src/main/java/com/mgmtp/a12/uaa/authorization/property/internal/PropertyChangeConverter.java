// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.property.internal;

import java.util.Arrays;
import java.util.List;

import org.javers.core.diff.changetype.PropertyChange;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.authorization.property.PropertyChangePathConverter;

@Component
@Order(Ordered.LOWEST_PRECEDENCE)
public class PropertyChangeConverter implements PropertyChangePathConverter<PropertyChange<?>> {

	@Override
	public List<String> convertPropertyPath(PropertyChange<?> change) {
		return Arrays.asList(change.getPropertyNameWithPath());
	}

}
