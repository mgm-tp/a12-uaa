// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.backend.internal;

import java.util.function.Supplier;

public final class LambdaUtils {

	private LambdaUtils() {
	}

	public interface ThrowingSupplier<T, E extends Throwable> {
		T get() throws E;

	}

	public static <T, E extends Throwable> Supplier<T> uncheckedSupplier(ThrowingSupplier<T, E> supplier) {
		return () -> {
			try {
				return supplier.get();
			} catch (Throwable e) {
				//throw new RuntimeException(e);
				throwAsUnchecked(e);
				return null;
			}
		};
	}

	@SuppressWarnings("unchecked")
	private static <E extends Throwable> void throwAsUnchecked(Throwable exception) throws E {
		throw (E) exception;
	}

}
