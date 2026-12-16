// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.integration;

public class Waiter {

	public static boolean sleep() throws InterruptedException {
		Thread.sleep(1000);
		return true;
	}

}
