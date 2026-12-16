// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.service;

import java.io.IOException;
import java.io.InputStreamReader;

import jakarta.inject.Inject;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import com.mgmtp.a12.kernel.md.model.api.IDocumentModel;
import com.mgmtp.a12.kernel.md.model.api.services.IDocumentModelResolver;
import com.mgmtp.a12.kernel.md.model.api.services.IDocumentModelSerializer;

@Component
public class AppModelResolverService implements IDocumentModelResolver {

	private static final Logger LOGGER = LoggerFactory.getLogger(AppModelResolverService.class);

	@Inject
	private ResourceLoader resourceLoader;

	@Inject
	protected IDocumentModelSerializer documentModelSerializer;

	@Override
	public IDocumentModel getDocumentModelById(String id) {
		String resource = "classpath:/%s.json".formatted(StringUtils.lowerCase(id));
		LOGGER.info("loading model resource [{}]", resource);
		Resource modelResource = resourceLoader.getResource(resource);
		try {
			return documentModelSerializer.deserialize(new InputStreamReader(modelResource.getInputStream()));
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

}
