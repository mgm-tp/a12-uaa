// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.benchmark;

import java.io.File;

import org.openjdk.jmh.results.format.ResultFormatType;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;
import org.openjdk.jmh.runner.options.VerboseMode;

public class BenchmarkAuthenticationRunner {
	public static void main(String[] args) throws RunnerException {
		File targetDir = new File(BenchmarkAuthenticationRunner.class.getProtectionDomain().getCodeSource().getLocation().getPath()).getParentFile();
		File destination = new File(targetDir, "results.csv");
		if (args.length > 0) {
			destination = new File(args[0]);
		}

		System.out.printf("Generating report to file [%s]%n", destination.getAbsolutePath());
		Options jmhRunnerOptions = new OptionsBuilder()
			// set the class name regex for benchmarks to search for to the current class
			.shouldFailOnError(true)
			.resultFormat(ResultFormatType.CSV)
			.result(destination.getAbsolutePath())
			.verbosity(VerboseMode.NORMAL)
			.include(".*")
			.build();
		new Runner(jmhRunnerOptions).run();
	}
}
