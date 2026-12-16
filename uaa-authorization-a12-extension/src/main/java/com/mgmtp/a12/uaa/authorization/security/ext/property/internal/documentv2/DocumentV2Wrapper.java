// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.security.ext.property.internal.documentv2;

import com.mgmtp.a12.kernel.md.document.apiV2.immutable.DocumentV2;

public class DocumentV2Wrapper {

	private DocumentV2 document;

	public DocumentV2Wrapper(DocumentV2 document) {
		super();
		this.document = document;
	}

	public DocumentV2 getDocument() {
		return document;
	}

	public void setDocument(DocumentV2 document) {
		this.document = document;
	}

}