// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.security;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.javers.core.changelog.ChangeProcessor;
import org.javers.core.commit.CommitMetadata;
import org.javers.core.diff.Change;
import org.javers.core.diff.changetype.NewObject;
import org.javers.core.diff.changetype.ObjectRemoved;
import org.javers.core.diff.changetype.PropertyChange;
import org.javers.core.diff.changetype.ReferenceChange;
import org.javers.core.diff.changetype.ValueChange;
import org.javers.core.diff.changetype.container.ArrayChange;
import org.javers.core.diff.changetype.container.ContainerChange;
import org.javers.core.diff.changetype.container.ListChange;
import org.javers.core.diff.changetype.container.SetChange;
import org.javers.core.diff.changetype.map.MapChange;
import org.javers.core.metamodel.object.GlobalId;
import org.springframework.core.GenericTypeResolver;

import com.mgmtp.a12.uaa.authorization.property.PropertyChangePathConverter;
import com.mgmtp.a12.uaa.authorization.property.internal.PropertyChangeConverter;

public class ResourceChangeLog implements ChangeProcessor<Set<String>> {

	private Set<String> changedPaths = new HashSet<>();
	private List<PropertyChangePathConverter> propertyChangeConverters;

	public ResourceChangeLog(Optional<List<PropertyChangePathConverter>> propertyChangeConverters) {
		//it guarantee at least default implementation since anyone instantiate it with deprecated constructor(s)
		this.propertyChangeConverters = propertyChangeConverters.orElse(Arrays.asList(new PropertyChangeConverter()));
	}

	@SuppressWarnings("rawtypes")
	@Override
	public void onContainerChange(ContainerChange containerChange) {
		//nothing here
	}

	@Override
	public void onListChange(ListChange listChange) {
		//nothing here	
	}

	@Override
	public void onObjectRemoved(ObjectRemoved objectRemoved) {
		//nothing here
	}

	@SuppressWarnings("rawtypes")
	@Override
	public void onPropertyChange(PropertyChange propertyChangeBase) {

		List<String> convertedProperties = propertyChangeConverters.stream()
			.filter(converter -> GenericTypeResolver.resolveTypeArgument(converter.getClass(), PropertyChangePathConverter.class)
				.isAssignableFrom(propertyChangeBase.getClass()))
			.findFirst()
			.map(converter -> converter.convertPropertyPath(propertyChangeBase))
			.orElse(Collections.emptyList());

		changedPaths.addAll(convertedProperties);
	}

	@Override
	public void onAffectedObject(GlobalId globalId) {
		//nothing here
	}

	@Override
	public Set<String> result() {
		return changedPaths;
	}

	@Override
	public void onCommit(CommitMetadata commitMetadata) {
		//nothing here

	}

	@Override
	public void beforeChangeList() {
		//nothing here

	}

	@Override
	public void afterChangeList() {
		//nothing here

	}

	@Override
	public void beforeChange(Change change) {
		//nothing here

	}

	@Override
	public void afterChange(Change change) {
		//nothing here

	}

	@Override
	public void onValueChange(ValueChange valueChange) {
		//nothing here

	}

	@Override
	public void onReferenceChange(ReferenceChange referenceChange) {
		//nothing here

	}

	@Override
	public void onNewObject(NewObject newObject) {
		//nothing here

	}

	@Override
	public void onSetChange(SetChange setChange) {
		//nothing here
	}

	@Override
	public void onArrayChange(ArrayChange arrayChange) {
		//nothing here

	}

	@SuppressWarnings("rawtypes")
	@Override
	public void onMapChange(MapChange mapChange) {
		//nothing here

	}

}
