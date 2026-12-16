// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.mgmtp.a12.kernel.md.document.apiV2.services.IDocumentV2Serializer;
import com.mgmtp.a12.kernel.md.facade.DocumentModelServiceFactory;
import com.mgmtp.a12.kernel.md.facade.DocumentServiceFactory;
import com.mgmtp.a12.kernel.md.model.api.services.IDocumentModelResolver;
import com.mgmtp.a12.kernel.md.model.api.services.IDocumentModelSerializer;

@Configuration
public class A12Config {
	@Bean
	public DocumentModelServiceFactory documentModelServiceFactory() {
		return new DocumentModelServiceFactory();
	}

	@Bean
	public IDocumentModelSerializer documentModelSerializer(DocumentModelServiceFactory documentServiceFactory) {
		return documentServiceFactory.createDocumentModelSerializer();
	}

	@Bean
	public DocumentServiceFactory documentServiceFactory(IDocumentModelResolver documentModelResolver) {
		return new DocumentServiceFactory(documentModelResolver);
	}

	@Bean
	public IDocumentV2Serializer documentSerializer(DocumentServiceFactory documentServiceFactory) {
		return documentServiceFactory.createDocumentV2Serializer();
	}
}
