// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.security.ext.property.internal;

import org.javers.common.string.PrettyValuePrinter;
import org.javers.core.diff.changetype.PropertyChange;
import org.javers.core.diff.changetype.PropertyChangeMetadata;

public class DocumentPropertyChange<T> extends PropertyChange<T> {

	private transient final T left;
	private transient final T right;

	public DocumentPropertyChange(PropertyChangeMetadata propertyChangeMetadata, T left, T right) {
		super(propertyChangeMetadata);
		this.left = left;
		this.right = right;
	}

	@Override
	public T getLeft() {
		return left;
	}

	@Override
	public T getRight() {
		return right;
	}

	@Override
	public String prettyPrint(PrettyValuePrinter valuePrinter) {
		return null;
	}

}
