// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.test;

/**
 * due to bug: 
 * https://github.com/openrewrite/rewrite-testing-frameworks/issues/502
 */
public class TestService {

	public String testMethod(String data) {
		return data;
	}

}
