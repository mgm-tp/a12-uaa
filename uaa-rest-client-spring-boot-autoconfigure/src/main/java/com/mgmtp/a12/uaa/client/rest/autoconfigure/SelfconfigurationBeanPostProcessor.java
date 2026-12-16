// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.autoconfigure;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;

import com.mgmtp.a12.uaa.client.rest.config.UAARestClientPropertiesResolver;
import com.mgmtp.a12.uaa.client.rest.config.properties.UAARestClientProperties;

/**
 * Resolves configuration by self-configuration if needed 
 *
 */
public class SelfconfigurationBeanPostProcessor implements BeanPostProcessor {

	private static final Logger LOGGER = LoggerFactory.getLogger(SelfconfigurationBeanPostProcessor.class);

	@Override
	public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
		Object result = bean;
		if (bean instanceof UAARestClientAutoconfigProperties loadedProperties) {
			UAARestClientProperties restConfig = loadedProperties.getRest();
			UAARestClientProperties finalConfiguration = UAARestClientPropertiesResolver.resolve(restConfig);
			if (!restConfig.equals(finalConfiguration)) {
				LOGGER.info("Rest clientProperties has been resolved from server URL");
			}
			loadedProperties.setRest(finalConfiguration);
			result = loadedProperties;
		}
		return result;
	}

}
