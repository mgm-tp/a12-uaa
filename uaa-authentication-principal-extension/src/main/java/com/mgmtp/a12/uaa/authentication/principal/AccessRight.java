// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal;

import java.io.Serializable;
import java.util.Comparator;

import jakarta.annotation.Generated;

/**
 * AccessRight creates abstraction allowing resource access restriction. It is used in Authorization
 */
@UAAJsonSerialization
public class AccessRight implements Serializable, Comparable<AccessRight> {

	private String name;
	private String description;

	public AccessRight() {
		super();
	}

	@Generated("SparkTools")
	private AccessRight(Builder builder) {
		this.name = builder.name;
		this.description = builder.description;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	@Override
	public int compareTo(AccessRight o) {
		return Comparator.comparing((AccessRight right) -> right.getName()).compare(this, o);
	}

	@Override
	public String toString() {
		return "AccessRight [name=" + name + ", description=" + description + "]";
	}

	/**
	 * Creates a builder to build {@link AccessRight} and initialize it with the given object.
	 * @param accessRight to initialize the builder with
	 * @return created builder
	 */
	@Generated("SparkTools")
	public static Builder builderFrom(AccessRight accessRight) {
		return new Builder(accessRight);
	}

	/**
	 * Builder to build {@link AccessRight}.
	 */
	@Generated("SparkTools")
	public static final class Builder {

		private String name;
		private String description;

		public Builder(String name) {
			this.name = name;
		}

		private Builder(AccessRight accessRight) {
			this.name = accessRight.name;
			this.description = accessRight.description;
		}

		public Builder withDescription(String description) {
			this.description = description;
			return this;
		}

		public AccessRight build() {
			return new AccessRight(this);
		}
	}
}
