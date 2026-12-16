// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.saml;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.opensaml.core.xml.XMLObject;
import org.opensaml.core.xml.schema.XSAny;
import org.opensaml.core.xml.schema.XSBoolean;
import org.opensaml.core.xml.schema.XSBooleanValue;
import org.opensaml.core.xml.schema.XSDateTime;
import org.opensaml.core.xml.schema.XSInteger;
import org.opensaml.core.xml.schema.XSString;
import org.opensaml.core.xml.schema.XSURI;
import org.opensaml.saml.saml2.core.Assertion;
import org.opensaml.saml.saml2.core.Attribute;
import org.opensaml.saml.saml2.core.AttributeStatement;
import org.springframework.util.CollectionUtils;

public class SamlAssertionUtils {

	public static Map<String, List<Object>> getAssertionAttributes(Assertion assertion) {
		Map<String, List<Object>> attributeMap = new LinkedHashMap<>();
		for (AttributeStatement attributeStatement : assertion.getAttributeStatements()) {
			for (Attribute attribute : attributeStatement.getAttributes()) {
				List<Object> attributeValues = new ArrayList<>();
				for (XMLObject xmlObject : attribute.getAttributeValues()) {
					Object attributeValue = getXmlObjectValue(xmlObject);
					if (attributeValue != null) {
						attributeValues.add(attributeValue);
					}
				}
				attributeMap.merge(attribute.getName(), attributeValues, (existingValue, newValue) -> {
					existingValue.addAll(attributeValues);
					return existingValue;
				});
			}
		}
		return attributeMap;
	}

	public static <T> Optional<T> getAttributeValue(Map<String, List<Object>> attributes, String attributeName, Class<T> requiredType) {
		Optional<?> attributeOpt = attributes.entrySet().stream()
			.filter(entry -> entry.getKey().equals(attributeName))
			.map(entry -> CollectionUtils.firstElement(entry.getValue()))
			.findFirst();
		return (Optional<T>) attributeOpt;
	}

	private static Object getXmlObjectValue(XMLObject xmlObject) {
		if (xmlObject instanceof XSAny any) {
			return any.getTextContent();
		}
		if (xmlObject instanceof XSString string) {
			return string.getValue();
		}
		if (xmlObject instanceof XSInteger integer) {
			return integer.getValue();
		}
		if (xmlObject instanceof XSURI rI) {
			return rI.getURI();
		}
		if (xmlObject instanceof XSBoolean boolean1) {
			XSBooleanValue xsBooleanValue = boolean1.getValue();
			return (xsBooleanValue != null) ? xsBooleanValue.getValue() : null;
		}
		if (xmlObject instanceof XSDateTime time) {
			return  time.getValue();
		}
		return xmlObject;
	}

}
