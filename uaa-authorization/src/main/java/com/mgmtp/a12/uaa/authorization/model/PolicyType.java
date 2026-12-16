// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.model;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;

public enum PolicyType {
	SpEL,
	A12Model;
	
	public static List<PolicyType> fromTypesList(String types) {
		List<PolicyType> activeTypes = Arrays.stream(StringUtils.split(types, ","))
			.map(StringUtils::trimToEmpty)
			.map(PolicyType::valueOf)
			.collect(Collectors.toList());
		return activeTypes;
	}
}
