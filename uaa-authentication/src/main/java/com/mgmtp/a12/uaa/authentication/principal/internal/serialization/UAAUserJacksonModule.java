// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal.internal.serialization;

import java.util.HashSet;

import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.jwt.internal.UserWrapper;
import com.mgmtp.a12.uaa.authentication.principal.UAAJacksonModule;
import com.mgmtp.a12.uaa.authentication.principal.UAAPrincipal;
import com.mgmtp.a12.uaa.authentication.principal.internal.UAALdapPrincipal;

import tools.jackson.core.Version;
import tools.jackson.databind.JacksonModule;
import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;

@Component
@ConditionalOnAuthentication({ AuthenticationType.LOCAL, AuthenticationType.ACTIVE_DIRECTORY_LDAP, AuthenticationType.SAML,
	AuthenticationType.UAA_ACCESS_TOKEN })
public class UAAUserJacksonModule extends UAAJacksonModule {

	public UAAUserJacksonModule() {
		super(UAAUserJacksonModule.class.getName(), new Version(1, 0, 0, null, null, null));
	}

	@Override
	public void configurePolymorphicTypeValidator(BasicPolymorphicTypeValidator.Builder builder) {
		builder
			.allowIfSubType(UAAPrincipal.class)
			.allowIfSubType(UAALdapPrincipal.class)
			.allowIfSubType(UserWrapper.class);
	}

	@Override
	public void setupModule(JacksonModule.SetupContext context) {
		context.setMixIn(UAAPrincipal.class, UaaPrincipalMixing.class);
		context.setMixIn(UAALdapPrincipal.class, UaaLdapPrincipalMixing.class);
		context.setMixIn(UserWrapper.class, UserWrapper.class);
		context.setMixIn(HashSet.class, ArrayWhitelistMixin.class);
	}

}
