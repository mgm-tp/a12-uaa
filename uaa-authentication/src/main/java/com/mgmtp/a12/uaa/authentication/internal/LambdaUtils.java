// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.internal;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public final class LambdaUtils {

	private LambdaUtils() {
	}

	@FunctionalInterface
	public interface Function_WithExceptions<T, R, E extends Exception> {
		R apply(T t) throws E;
	}

	@FunctionalInterface
	public interface Predicate_WithExceptions<T, E extends Exception> {
		boolean test(T t) throws E;
	}

	public interface ThrowingConsumer<T, E extends Throwable> {
		void accept(T t) throws E;

	}

	public static <T, E extends Throwable> Consumer<T> uncheckedConsumer(ThrowingConsumer<T, E> consumer) {
		return (t) -> {
			try {
				consumer.accept(t);
			} catch (Throwable e) {
				//throw new RuntimeException(e);
				throwAsUnchecked(e);
			}
		};
	}
	
	public static <T, E extends Throwable> Consumer<T> uncheckedConsumerWithNoException(ThrowingConsumer<T, E> consumer) {
		return (t) -> {
			try {
				consumer.accept(t);
			} catch (Throwable e) {
				//nothing here
			}
		};
	}


	public static <T, R, E extends Exception> Function<T, R> uncheckedFunction(Function_WithExceptions<T, R, E> function) throws E {
		return t -> {
			try {
				return function.apply(t);
			} catch (Exception exception) {
				throwAsUnchecked(exception);
				return null;
			}
		};
	}

	public static <T, R, E extends Exception> Function<T, R> uncheckedFunctionWithNoException(Function_WithExceptions<T, R, E> function) throws E {
		return t -> {
			try {
				return function.apply(t);
			} catch (Exception exception) {
				return null;
			}
		};
	}

	public static <T, E extends Exception> Predicate<T> uncheckedPredicateWithNoException(Predicate_WithExceptions<T, E> predicate) throws E {
		return t -> {
			try {
				return predicate.test(t);
			} catch (Exception exception) {
				return false;
			}
		};
	}

	@SuppressWarnings("unchecked")
	private static <E extends Throwable> void throwAsUnchecked(Throwable exception) throws E {
		throw (E) exception;
	}

}
