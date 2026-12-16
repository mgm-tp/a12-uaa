// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.internal;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ComponentScan.Filter;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;

import com.mgmtp.a12.uaa.authentication.web.internal.TokenHandlingController;

@Configuration
@ComponentScan(basePackages = { "com.mgmtp.a12.uaa.authentication" }
	,excludeFilters = @Filter(type = FilterType.ASSIGNABLE_TYPE, classes = TokenHandlingController.class)
)
public class AuthenticationConfiguration {

}
