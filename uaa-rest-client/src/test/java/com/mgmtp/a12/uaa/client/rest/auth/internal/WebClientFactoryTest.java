// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.internal;

import org.htmlunit.WebClient;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class WebClientFactoryTest {

	@Test
	void createWebClientTest() {
		WebClient webClient = WebClientFactory.createWebClient();

		Assertions.assertTrue(webClient.getOptions().isRedirectEnabled());
		Assertions.assertTrue(webClient.getOptions().isJavaScriptEnabled());
		Assertions.assertFalse(webClient.getOptions().isThrowExceptionOnFailingStatusCode());
		Assertions.assertFalse(webClient.getOptions().isThrowExceptionOnScriptError());
		webClient.getCssErrorHandler().error(null);
		webClient.getCssErrorHandler().fatalError(null);
		webClient.getCssErrorHandler().warning(null);

		webClient.close();
	}

}