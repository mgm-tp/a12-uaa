// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.security.ext.property.internal.documentv2;

import java.util.List;
import java.util.stream.Collectors;

import org.javers.core.diff.changetype.PropertyChange;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.authorization.property.PropertyChangePathConverter;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class DocumentV2PropertyChangeConverter implements PropertyChangePathConverter<DocumentV2Changes> {

	@Override
	public List<String> convertPropertyPath(DocumentV2Changes change) {
		return change.getPropertyChanges().stream()
			.map(PropertyChange::getPropertyName)
			.collect(Collectors.toList());
	}

}
