// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StaticController {

	@GetMapping("/uri-based-authorization/forbidden")
	public String uriBasedAuthorizationForbidden() {
		return "If you can see me, there must be something wrong.";
	}

	@PostMapping("/uri-based-authorization/ok")
	public String uriBasedAuthorizationOk() {
		return "Successful";
	}

	@PreAuthorize("hasUAAPermission('Anonymous')")
	@GetMapping("/anonymousEndpoint")
	@ResponseBody
	public String anonymousEndpoint() {
		return "OK";
	}

	@GetMapping(value = "/image")
	public ResponseEntity<byte[]> getImage() throws IOException {
		ClassPathResource imageFile = new ClassPathResource("/images/background.jpg");
		byte[] imageBytes = Files.readAllBytes(Path.of(imageFile.getURI()));
		return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(imageBytes);
	}
}
