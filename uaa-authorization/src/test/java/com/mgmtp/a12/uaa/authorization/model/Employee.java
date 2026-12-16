// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.model;

import java.io.Serializable;
import java.util.LinkedList;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

@Entity
//@ValueObject
public class Employee implements Serializable {

		@Id
	//	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	//	@Column(nullable = false)
	private String firstName;
	//	@Column(nullable = false)
	private String lastName;
	//	@Column(nullable = false)
	private int age;

	@OneToMany
	private List<FamilyMember> familyMembers = new LinkedList<>();

	public Employee(Long id, String firstName, String lastName, int age, List<FamilyMember> familyMembers) {
		this.id = id;
		this.firstName = firstName;
		this.lastName = lastName;
		this.age = age;
		this.familyMembers = familyMembers;
	}

	public Employee(Long id, String firstName, String lastName, int age) {
		this.id = id;
		this.firstName = firstName;
		this.lastName = lastName;
		this.age = age;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String sureName) {
		this.lastName = sureName;
	}

	public int getAge() {
		return age;
	}

	public void setAge(int age) {
		this.age = age;
	}

	public List<FamilyMember> getFamilyMembers() {
		return familyMembers;
	}

	public void setFamilyMembers(List<FamilyMember> familyMembers) {
		this.familyMembers = familyMembers;
	}

	@Override
	public String toString() {
		return "Employee [id=" + id + ", firstName=" + firstName + ", sureName=" + lastName + ", age=" + age + "]";
	}

}
