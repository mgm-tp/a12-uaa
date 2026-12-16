// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.setup;

import jakarta.inject.Inject;

import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.authorization.UAASecurityBypass;

@Component
public class ExampleStartUpListener {

	@Inject
	private DataSetup dataSetup;

	@Inject
	private UAASecurityBypass securityBypass;

	@EventListener
	public void initializeApplication(@SuppressWarnings("unused") ContextRefreshedEvent event) {
		securityBypass.runWithSecurityBypass(() -> {
			dataSetup.init();
		});
	}

}
