// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.autoconfigure;

import java.util.LinkedList;
import java.util.List;

import jakarta.annotation.PostConstruct;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;

import com.mgmtp.a12.uaa.authorization.autoconfigure.security.internal.SecuredContext;

@ConfigurationProperties("mgmtp.a12.uaa.authorization.web")
public class AuthorizationWebProperties {

	private static final String RELATIVE_PATH = "RelativePath";

	private List<SecuredContext> uriSecuredContexts = new LinkedList<>();
	private String contextPath = "/";

	@Value("${management.endpoints.web.base-path:/actuator}/**")
	private String actuatorPath;

	public List<SecuredContext> getUriSecuredContexts() {
		return uriSecuredContexts;
	}

	public void setUriSecuredContexts(List<SecuredContext> uriSecuredContexts) {
		this.uriSecuredContexts = uriSecuredContexts;
	}

	public String getContextPath() {
		return StringUtils.removeEnd(contextPath, "/");
	}

	public void setContextPath(String contextPath) {
		this.contextPath = contextPath;
	}

	@PostConstruct
	void setDefault() {
		if (uriSecuredContexts.isEmpty()) {
			//set default value
			uriSecuredContexts.add(new SecuredContext(actuatorPath, RELATIVE_PATH));
		}
	}
}
