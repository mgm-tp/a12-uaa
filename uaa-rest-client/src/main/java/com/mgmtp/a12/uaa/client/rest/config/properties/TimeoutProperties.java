/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 *
 * Copyright (c) 2012-2026 mgm technology partners GmbH
 *
 * Dual License
 * ------------
 * This source file is part of the mgm A12 Platform and available under
 * a choice of two different licenses:
 *
 * 1. Open-Source License – EUPL v1.2
 *    You may redistribute and/or modify this file under the terms of the
 *    European Union Public License, version 1.2 - see https://eupl.eu/.
 *
 * 2. Commercial License
 *    Alternatively, you may obtain a commercial license from
 *    mgm technology partners GmbH, that permits use of this software
 *    under different terms (including support and maintenance services).
 *
 *    Please contact a12-license@mgm-tp.com for more information.
 *
 * You must select and comply with exactly one of the above license options.
 *
 * Warranty Disclaimer (applies to either option)
 * ----------------------------------------------
 * THIS SOFTWARE IS PROVIDED “AS IS” AND WITHOUT WARRANTY OF ANY KIND,
 * WHETHER EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES
 * OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NON-INFRINGEMENT, EXCEPT WHERE SUCH DISCLAIMERS ARE HELD TO BE
 * LEGALLY INVALID. SEE THE RESPECTIVE LICENSE TEXT FOR DETAILS.
 */
package com.mgmtp.a12.uaa.client.rest.config.properties;

import java.time.Duration;

/**
 * HTTP timeouts applied to the HTTP client used by the UAA REST client.
 * <p>
 * All properties are optional. A property that is not set falls back to five minutes as soon as at least one of the
 * other properties is set. If none of them is set at all, the default HTTP client of the underlying REST server
 * connector is used and none of these settings takes effect.
 * <p>
 * A value of zero means an infinite timeout, following the semantics of {@code org.apache.hc.core5.util.Timeout#INFINITE}.
 * Negative values are rejected.
 */
public class TimeoutProperties {

	private Duration connectTimeout;
	private Duration socketTimeout;
	private Duration responseTimeout;
	private Duration connectionRequestTimeout;

	/**
	 * @return the maximum time to wait until a connection to the server is established
	 */
	public Duration getConnectTimeout() {
		return connectTimeout;
	}

	public void setConnectTimeout(Duration connectTimeout) {
		this.connectTimeout = connectTimeout;
	}

	/**
	 * @return the maximum period of inactivity between two consecutive data packets on an established connection
	 */
	public Duration getSocketTimeout() {
		return socketTimeout;
	}

	public void setSocketTimeout(Duration socketTimeout) {
		this.socketTimeout = socketTimeout;
	}

	/**
	 * @return the maximum time to wait for the response of a request
	 */
	public Duration getResponseTimeout() {
		return responseTimeout;
	}

	public void setResponseTimeout(Duration responseTimeout) {
		this.responseTimeout = responseTimeout;
	}

	/**
	 * @return the maximum time to wait for a connection from the connection pool
	 */
	public Duration getConnectionRequestTimeout() {
		return connectionRequestTimeout;
	}

	public void setConnectionRequestTimeout(Duration connectionRequestTimeout) {
		this.connectionRequestTimeout = connectionRequestTimeout;
	}

	/**
	 * @return {@code true} if at least one of the timeouts is configured
	 */
	public boolean isAnyConfigured() {
		return connectTimeout != null || socketTimeout != null || responseTimeout != null || connectionRequestTimeout != null;
	}

	@Override
	public String toString() {
		return "TimeoutProperties{" +
			"connectTimeout=" + connectTimeout +
			", socketTimeout=" + socketTimeout +
			", responseTimeout=" + responseTimeout +
			", connectionRequestTimeout=" + connectionRequestTimeout +
			'}';
	}

}
