// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.jwt.encryption.internal;

import com.mgmtp.a12.uaa.authentication.jwt.encryption.DataEncoder;

public class BypassingEncoder implements DataEncoder {

	@Override
	public String encrypt(String data) {
		return data;
	}

	@Override
	public String decrypt(String encrypted) {
		return encrypted;
	}

}
