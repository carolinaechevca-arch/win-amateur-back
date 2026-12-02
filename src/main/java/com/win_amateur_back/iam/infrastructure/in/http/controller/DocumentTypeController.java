package com.win_amateur_back.iam.infrastructure.in.http.controller;

import java.util.List;

import com.win_amateur_back.iam.infrastructure.util.HttpConstants;
import com.win_amateur_back.iam.infrastructure.in.http.dto.response.DocumentTypeResponse;
import com.win_amateur_back.iam.infrastructure.in.http.mapper.DocumentTypeMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping(HttpConstants.DOCUMENT_TYPES_PATH)
@RequiredArgsConstructor
public class DocumentTypeController {

	private final DocumentTypeMapper documentTypeMapper;

	@GetMapping
	public ResponseEntity<List<DocumentTypeResponse>> findAll() {
		return ResponseEntity.ok(documentTypeMapper.toResponses());
	}
}
