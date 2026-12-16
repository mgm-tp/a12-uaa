// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.security.ext.property.internal.documentv2;

import com.mgmtp.a12.kernel.md.document.apiV2.immutable.DocumentV2;
import com.mgmtp.a12.uaa.authorization.property.internal.ResourceConverter;

public class DocumentV2ResourceConverter implements ResourceConverter<DocumentV2, DocumentV2Wrapper> {

	@Override
	public DocumentV2Wrapper convert(DocumentV2 source) {
		return new DocumentV2Wrapper(source);
	}
}
