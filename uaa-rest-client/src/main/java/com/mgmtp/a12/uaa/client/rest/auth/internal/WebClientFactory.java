// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.internal;

import org.htmlunit.WebClient;
import org.htmlunit.cssparser.parser.CSSErrorHandler;
import org.htmlunit.cssparser.parser.CSSException;
import org.htmlunit.cssparser.parser.CSSParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class WebClientFactory {

	private static final Logger LOG = LoggerFactory.getLogger(WebClientFactory.class);

	public static WebClient createWebClient() {
		try {
			WebClient webClient = new WebClient();
			webClient.getOptions().setRedirectEnabled(true);
			webClient.getOptions().setJavaScriptEnabled(true);
			webClient.getOptions().setThrowExceptionOnFailingStatusCode(false);
			webClient.getOptions().setThrowExceptionOnScriptError(false);
			webClient.setWebConnection(new UAAWebConnection());
			webClient.setCssErrorHandler(new CSSErrorHandler() {

				@Override
				public void warning(CSSParseException exception) throws CSSException {
					//stay silent

				}

				@Override
				public void fatalError(CSSParseException exception) throws CSSException {
					//stay silent

				}

				@Override
				public void error(CSSParseException exception) throws CSSException {
					//stay silent

				}
			});
			return webClient;
		} catch (Throwable t) {
			LOG.error("Error creating web client {}", t.getMessage(), t);
			throw t;
		}
	}

}
