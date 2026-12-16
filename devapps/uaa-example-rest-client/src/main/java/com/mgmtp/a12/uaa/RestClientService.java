// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa;

import jakarta.inject.Inject;

import org.apache.commons.lang3.builder.ReflectionToStringBuilder;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.mgmtp.a12.uaa.client.rest.AuthenticationRestClient;
import com.mgmtp.a12.uaa.client.rest.CurrentUser;

@Service
public class RestClientService {

	@Inject
	private AuthenticationRestClient authenticationRestClient;

	@Scheduled(cron = "*/10 * * * * *")
	public void getCurrentUser() {
		CurrentUser response = authenticationRestClient.currentUser();
		System.out.println("Server response post: " + ReflectionToStringBuilder.reflectionToString(response));
	}

}

