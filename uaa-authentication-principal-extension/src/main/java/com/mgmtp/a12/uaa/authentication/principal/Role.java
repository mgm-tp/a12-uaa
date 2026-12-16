// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal;

import java.io.Serializable;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;

import jakarta.annotation.Generated;

import org.springframework.security.core.GrantedAuthority;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * Role provides mapping between users and access rights. Each user can have multiple roles assigned and each role
 * can have multiple access rights assigned
 */
@UAAJsonSerialization
public class Role implements GrantedAuthority, Serializable, Comparable<Role> {

	private String name;
	private String description;
	private Set<AccessRight> accessRights = new HashSet<>();

	public Role() {
		super();
	}

	@Generated("SparkTools")
	private Role(Builder builder) {
		this.name = builder.name;
		this.description = builder.description;
		this.accessRights = builder.accessRights;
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

	public Set<AccessRight> getAccessRights() {
		return accessRights;
	}

	public void setAccessRights(Set<AccessRight> accessRights) {
		this.accessRights = accessRights;
	}

	/**
	 * @param accessRight AccessRight that will be added to the rest of the accessRights
	 */
	public void addAccessRight(AccessRight accessRight) {
		accessRights.add(accessRight);
	}

	/**
	 * Removes AccessRight from AccessRights of a role
	 * @param accessRight to be removed from other access rights
	 */
	public void removeAccessRight(AccessRight accessRight) {
		accessRights.remove(accessRight);
	}

	@JsonIgnore
	@Override
	public String getAuthority() {
		return getName();
	}

	public int compareTo(Role other) {
		return Comparator.comparing((Role r) -> r.getName()).compare(this, other);
	}

	@Override
	public String toString() {
		return "Role [name=" + name + ", description=" + description + ", accessRights=" + accessRights + "]";
	}

	/**
	 * Creates a builder to build {@link Role} and initialize it with the given object.
	 * @param role to initialize the builder with
	 * @return created builder
	 */
	@Generated("SparkTools")
	public static Builder builderFrom(Role role) {
		return new Builder(role);
	}

	@Generated("SparkTools")
	public static Builder builderFrom(GrantedAuthority grantedAuthority) {
		return new Builder(grantedAuthority);
	}

	/**
	 * Builder to build {@link Role}.
	 */
	@Generated("SparkTools")
	public static final class Builder {
		private String name;
		private String description;
		private Set<AccessRight> accessRights = new HashSet<>();

		public Builder(String name) {
			this.name = name;
		}

		private Builder(Role role) {
			this.name = role.name;
			this.description = role.description;
			this.accessRights = role.accessRights;
		}

		private Builder(GrantedAuthority grantedAuthority) {
			this.name = grantedAuthority.getAuthority();
		}

		public Builder withDescription(String description) {
			this.description = description;
			return this;
		}

		public Builder withAccessRights(Set<AccessRight> accessRights) {
			this.accessRights = accessRights;
			return this;
		}

		public Role build() {
			return new Role(this);
		}
	};
}
