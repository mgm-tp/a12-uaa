// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.service;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

import com.mgmtp.a12.kernel.md.document.apiV2.immutable.DocumentV2;

@Component
public class DocumentUpdateOperation {

	@PreAuthorize("hasUAAPropertyPermission(#persistedDocument, #updatedDocument)")
	public void updateDocuments(DocumentV2 persistedDocument, DocumentV2 updatedDocument) {
		//nothing just permission check. We don't persist anything
	}

}
