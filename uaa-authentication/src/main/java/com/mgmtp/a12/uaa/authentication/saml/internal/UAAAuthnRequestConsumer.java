// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.saml.internal;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import org.opensaml.saml.saml2.core.AuthnRequest;
import org.opensaml.saml.saml2.core.RequestedAuthnContext;
import org.springframework.security.saml2.provider.service.web.authentication.OpenSaml5AuthenticationRequestResolver.AuthnRequestContext;

import com.mgmtp.a12.uaa.authentication.saml.RequestContextDataGenerator;
import com.mgmtp.a12.uaa.authentication.saml.RequestExtension;
import com.mgmtp.a12.uaa.authentication.saml.RequestExtensionsDataGenerator;

public class UAAAuthnRequestConsumer implements Consumer<AuthnRequestContext> {

	private boolean forceAuth;
	private Optional<RequestExtensionsDataGenerator> extensionDataGenerator;
	private Optional<RequestContextDataGenerator> requestContextDataGenerator;
	private ExtensionDataConverter extensionsConverter = new ExtensionDataConverter();
	private AuthContextDataConverter authContextDataConverter = new AuthContextDataConverter();

	public UAAAuthnRequestConsumer(boolean forceAuth, Optional<RequestExtensionsDataGenerator> extensionDataGenerator,
		Optional<RequestContextDataGenerator> requestContextDataGenerator) {
		this.forceAuth = forceAuth;
		this.extensionDataGenerator = extensionDataGenerator;
		this.requestContextDataGenerator = requestContextDataGenerator;
	}

	@Override
	public void accept(AuthnRequestContext requestContext) {
		AuthnRequest authnRequest = requestContext.getAuthnRequest();
		authnRequest.setForceAuthn(forceAuth);
		extensionDataGenerator.ifPresent(generator -> {
			List<RequestExtension> extensionData = generator.generateExtensionData();
			authnRequest.setExtensions(extensionsConverter.buildExtensions(extensionData));
		});
		requestContextDataGenerator.ifPresent(generator -> {
			RequestedAuthnContext requestedAuthnContext = authContextDataConverter.buildRequestContext(generator);
			authnRequest.setRequestedAuthnContext(requestedAuthnContext);
		});
	}

}
