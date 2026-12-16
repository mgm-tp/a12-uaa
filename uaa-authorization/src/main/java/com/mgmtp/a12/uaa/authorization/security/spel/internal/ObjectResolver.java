// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.security.spel.internal;

import java.util.Optional;

import org.springframework.aop.framework.Advised;
import org.springframework.aop.support.AopUtils;
import org.springframework.util.Assert;

public class ObjectResolver {

	public static  Object resolveDataObject(Object domainObject) {
		Object plainObject = getUltimateTargetObject(domainObject);
		if (plainObject instanceof Optional<?> optional) {
			plainObject = optional.orElse(null);
		}
		return plainObject;
	
	}

	private static <T> T getUltimateTargetObject(Object candidate) {
		Assert.notNull(candidate, "Candidate must not be null");
		try {
			if (AopUtils.isAopProxy(candidate) && candidate instanceof Advised advised) {
				T target = (T) advised.getTargetSource().getTarget();
				if (target != null) {
					return getUltimateTargetObject(target);
				}
			}
		}
		catch (Throwable ex) {
			throw new IllegalStateException("Failed to unwrap proxied object", ex);
		}
		return (T) candidate;
	}

}
