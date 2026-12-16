// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.autoconfigure;

import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionMessage;
import org.springframework.boot.autoconfigure.condition.ConditionOutcome;
import org.springframework.boot.autoconfigure.condition.SpringBootCondition;
import org.springframework.boot.context.properties.bind.BindResult;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties.Oauth2Properties.ResourceServer.Tenant;

public class MultiTenantsCondition extends SpringBootCondition {

	@Override
	public ConditionOutcome getMatchOutcome(ConditionContext context, AnnotatedTypeMetadata metadata) {
		ConditionMessage.Builder message = ConditionMessage.forCondition("mgmtp.a12.uaa.authentication.oauth2.resourceserver.tenants");
		BindResult<Tenant[]> specified = Binder.get(context.getEnvironment())
			.bind("mgmtp.a12.uaa.authentication.oauth2.resourceserver.tenants", Tenant[].class);
		if (!specified.isBound() || List.of(specified.get()).isEmpty()) {
			return ConditionOutcome.noMatch(message.because("did not configure"));
		}
		return ConditionOutcome.match();
	}
}
