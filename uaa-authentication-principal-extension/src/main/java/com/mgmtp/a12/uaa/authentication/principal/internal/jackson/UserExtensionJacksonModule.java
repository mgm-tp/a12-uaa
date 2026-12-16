// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal.internal.jackson;

import java.util.Collections;

import jakarta.inject.Inject;

import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.principal.AccessRight;
import com.mgmtp.a12.uaa.authentication.principal.ExtendedPrincipal;
import com.mgmtp.a12.uaa.authentication.principal.PrincipalFactory;
import com.mgmtp.a12.uaa.authentication.principal.Role;
import com.mgmtp.a12.uaa.authentication.principal.UAAJacksonModule;

import tools.jackson.core.Version;
import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;

@Component
@ConditionalOnAuthentication({ AuthenticationType.LOCAL, AuthenticationType.ACTIVE_DIRECTORY_LDAP, AuthenticationType.SAML,
	AuthenticationType.UAA_ACCESS_TOKEN })
public class UserExtensionJacksonModule extends UAAJacksonModule {

	@Inject
	private PrincipalFactory userFactory;

	public UserExtensionJacksonModule() {
		super(UserExtensionJacksonModule.class.getName(), new Version(1, 0, 0, null, null, null));
	}

	@Override public void configurePolymorphicTypeValidator(BasicPolymorphicTypeValidator.Builder builder) {
		builder
			.allowIfSubType(AccessRight.class)
			.allowIfSubType(Role.class)
			.allowIfSubType(ExtendedPrincipal.class);
	}

	@Override
	public void setupModule(SetupContext context) {
		context.setMixIn(userFactory.createPrincipal(getClass().getName(), Collections.emptyList()).getClass(), UaaExtendedUserMixin.class);
	}

}
