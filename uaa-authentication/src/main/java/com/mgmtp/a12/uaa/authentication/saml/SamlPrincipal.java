// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.saml;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.saml2.provider.service.authentication.Saml2AuthenticatedPrincipal;

/**
 * Required principal type for SAML. It extends {@link UserDetails}
 * but also {@link Saml2AuthenticatedPrincipal} required by spring security SAML implementation.
 *
 */
public interface SamlPrincipal extends UserDetails, Saml2AuthenticatedPrincipal {

}
