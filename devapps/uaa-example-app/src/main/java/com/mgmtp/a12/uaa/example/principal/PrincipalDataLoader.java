// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.principal;

import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.authentication.local.UAAExtendedPrincipalDataLoader;

@Component
public class PrincipalDataLoader implements UAAExtendedPrincipalDataLoader {
	@Override
	public Object loadExtendedPrincipalData(String userName) {
		return new PrincipalMetadata("This is %s's nationality".formatted(userName));
	}
}
