// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.authentication.ldap.principal_extension;

import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Profile;
import org.springframework.ldap.core.DirContextOperations;
import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.principal.AbstractExtendedPrincipal;
import com.mgmtp.a12.uaa.authentication.principal.PropertyExtractor;

@Component
@ConditionalOnAuthentication(AuthenticationType.ACTIVE_DIRECTORY_LDAP)
@Profile("principal")
public class LdapProjectPropertyExtractor implements PropertyExtractor<DirContextOperations> {

	@Override
	public String extractProperty(AbstractExtendedPrincipal<?> user, DirContextOperations payload, String propertyName) {
		String nationality = null;
		if (StringUtils.equals(propertyName, "nationality")) {
			if ("admin".equals(user.getUsername())) {
				nationality = "VN";
			} else if ("tom".equals(user.getUsername())) {
				nationality = "CZ";
			}
		}
		return nationality;
	}
}
