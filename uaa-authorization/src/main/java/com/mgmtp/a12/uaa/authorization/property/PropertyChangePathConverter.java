// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.property;

import java.util.List;

import org.javers.core.diff.Change;

/**
 * Converts a {@link Change} into list of affected paths.
 * <p>
 * Javers is designed to have 1 - 1 relation between {@link Change} and affected property path.
 * This  is impossible with a kernel types.
 * 
 * @param <T>
 */
public interface PropertyChangePathConverter<T extends Change> {

	List<String> convertPropertyPath(T change);

}
