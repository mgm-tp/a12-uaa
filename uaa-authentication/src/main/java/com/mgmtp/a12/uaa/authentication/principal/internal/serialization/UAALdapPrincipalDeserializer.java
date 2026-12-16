// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal.internal.serialization;

import com.mgmtp.a12.uaa.authentication.principal.UAAPrincipal;
import com.mgmtp.a12.uaa.authentication.principal.internal.UAALdapPrincipal;

import tools.jackson.core.JacksonException;
import tools.jackson.core.ObjectReadContext;
import tools.jackson.databind.JsonNode;

public class UAALdapPrincipalDeserializer extends UAAPrincipalDeserializer {

	@Override
	protected UAALdapPrincipal<?> deserializeInternal(ObjectReadContext rc, JsonNode jsonNode) throws JacksonException {
		UAAPrincipal<?> uaaUser = super.deserializeInternal(rc, jsonNode);

		UAALdapPrincipal<?> uaaLdapUser = UAALdapPrincipal.createLdapUser(uaaUser);
		uaaLdapUser.setDn(readJsonNode(jsonNode, "dn").asText());
		return uaaLdapUser;
	}
}
