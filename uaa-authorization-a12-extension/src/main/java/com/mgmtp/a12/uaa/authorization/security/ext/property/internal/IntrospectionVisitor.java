// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.security.ext.property.internal;

import java.util.LinkedList;
import java.util.List;
import java.util.Stack;

import org.apache.commons.lang3.StringUtils;

import com.mgmtp.a12.kernel.md.model.api.IElement;
import com.mgmtp.a12.kernel.md.model.api.IField;
import com.mgmtp.a12.kernel.md.model.api.IGroup;
import com.mgmtp.a12.kernel.md.model.api.visitor.DocumentModelVisitor;
import com.mgmtp.a12.kernel.md.model.api.visitor.DocumentModelWalker.VisitProcess;

public class IntrospectionVisitor extends DocumentModelVisitor {

	private static final String PATH_SEPARATOR = ".";
	private static final String COLLECTION = "[]";
	
	private Stack<String> nameStack = new Stack<>();
	private List<String> paths = new LinkedList<>();

	@Override
	public VisitProcess visitField(IField field) {
		nameStack.add(field.getName());
		return super.visitField(field);
	}

	@Override
	public VisitProcess visitElement(IElement element) {
		return super.visitElement(element);
	}

	@Override
	public VisitProcess visitGroup(IGroup group) {
		String path = group.getName();
		if (group.getRepeatability() > 1) {
			path += COLLECTION;
		}
		nameStack.add(path);
		return super.visitGroup(group);
	}

	@Override
	public void leaveElement(IElement element) {
		if (element instanceof IField) {
			computePath();
		}
		if (element instanceof IField || element instanceof IGroup) {
			//we need to ignore types for which we don't have visit methods 
			nameStack.pop();
		}
		super.leaveElement(element);
	}

	private void computePath() {
		List<String> path = new LinkedList<>();
		nameStack.forEach(path::add);
		String completePath = StringUtils.join(path, PATH_SEPARATOR);
		paths.add(completePath);
	}

	public List<String> getPaths() {
		return paths;
	}
}
