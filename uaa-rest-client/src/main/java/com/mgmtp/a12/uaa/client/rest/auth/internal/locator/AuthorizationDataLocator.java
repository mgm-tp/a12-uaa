// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.internal.locator;

import org.springframework.core.convert.converter.Converter;

import com.mgmtp.a12.uaa.client.rest.auth.AuthorizationData;

public interface AuthorizationDataLocator<In> extends Converter<In, AuthorizationData> {

}
