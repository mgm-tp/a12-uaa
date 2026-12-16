// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.cache.internal;

import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

import org.apache.commons.lang3.ArrayUtils;

public class WrappedInputStream extends FilterInputStream {

	private byte[] body = new byte[] {};

	protected WrappedInputStream(InputStream in) {
		super(in);
	}

	@Override
	public int read() throws IOException {
		return super.read();
	}

	@Override
	public int read(byte[] b) throws IOException {
		int readBytes = super.read(b);
		combineData(b, readBytes);
		return readBytes;
	}

	@Override
	public int read(byte[] b, int off, int len) throws IOException {
		int readBytes = super.read(b, off, len);
		combineData(b, readBytes);
		return readBytes;
	}

	private void combineData(byte[] readBytes, int length) {
		byte[] effectiveBytes = Arrays.copyOf(readBytes, length + 1);
		body = ArrayUtils.addAll(body, effectiveBytes);
	}

	public byte[] getBody() {
		return body;
	}

}
