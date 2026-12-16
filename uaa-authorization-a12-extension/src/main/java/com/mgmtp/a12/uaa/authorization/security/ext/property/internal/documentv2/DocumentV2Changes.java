// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.security.ext.property.internal.documentv2;

import java.util.List;

import org.javers.common.string.PrettyValuePrinter;
import org.javers.core.diff.changetype.PropertyChange;
import org.javers.core.diff.changetype.PropertyChangeMetadata;

import com.mgmtp.a12.kernel.md.document.apiV2.immutable.DocumentV2;
import com.mgmtp.a12.uaa.authorization.security.ext.property.internal.DocumentPropertyChange;

public class DocumentV2Changes extends PropertyChange<DocumentV2> {

	private List<DocumentPropertyChange<?>> propertyChanges;

	private final transient DocumentV2 left;
	private final transient DocumentV2 right;

	public DocumentV2Changes(PropertyChangeMetadata propertyChangeMetadata, List<DocumentPropertyChange<?>> propertyChanges, DocumentV2 left,
		DocumentV2 right) {
		super(propertyChangeMetadata);
		this.left = left;
		this.right = right;
		this.propertyChanges = propertyChanges;
	}

	@Override
	public DocumentV2 getLeft() {
		return left;
	}

	@Override
	public DocumentV2 getRight() {
		return right;
	}

	@Override
	public String prettyPrint(PrettyValuePrinter valuePrinter) {
		return null;
	}

	public List<DocumentPropertyChange<?>> getPropertyChanges() {
		return propertyChanges;
	}

}
