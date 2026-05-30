package com.hutech.drivers.controller;

import com.hutech.commons.dto.ApiResponse;
import com.hutech.commons.dto.PaginationResponse;
import com.hutech.commons.exception.ResourceNotFoundException;
import com.hutech.drivers.dto.DriversDTO;
import com.hutech.drivers.service.DriversService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.Locale;

@RestController
@RequestMapping("/api/drivers")
@RequiredArgsConstructor
public class DriversController {
    private static final Logger logger = LoggerFactory.getLogger(DriversController.class);
    private final DriversService driversService;

    @PostMapping
    public ResponseEntity<ApiResponse<DriversDTO>> createDrivers(
            @Valid @RequestBody DriversDTO driversDTO,
            @RequestHeader(value = "Accept-Language", defaultValue = "en") String acceptLanguage) {
        logger.info("Received request to create drivers");
        return ResponseEntity.status(201).body(driversService.createDrivers(driversDTO, Locale.forLanguageTag(acceptLanguage)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DriversDTO>> updateDrivers(
            @PathVariable String id,
            @Valid @RequestBody DriversDTO driversDTO,
            @RequestHeader(value = "Accept-Language", defaultValue = "en") String acceptLanguage) {
        logger.info("Received request to update drivers with id: {}", id);
        try {
            ApiResponse<DriversDTO> response = driversService.updateDrivers(id, driversDTO, Locale.forLanguageTag(acceptLanguage));
            return ResponseEntity.ok(response);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(404)
                    .body(new ApiResponse<>("failure", e.getMessage(), null));
        }
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<DriversDTO>> patchDrivers(
            @PathVariable String id,
            @Valid @RequestBody DriversDTO driversDTO,
            @RequestHeader(value = "Accept-Language", defaultValue = "en") String acceptLanguage) {
        logger.info("Received request to patch drivers with id: {}", id);
        try {
            ApiResponse<DriversDTO> response = driversService.patchDrivers(id, driversDTO, Locale.forLanguageTag(acceptLanguage));
            return ResponseEntity.ok(response);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(404)
                    .body(new ApiResponse<>("failure", e.getMessage(), null));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteDrivers(
            @PathVariable String id,
            @RequestHeader(value = "Accept-Language", defaultValue = "en") String acceptLanguage) {
        logger.info("Received request to delete drivers with id: {}", id);
        try {
            ApiResponse<Void> response = driversService.deleteDrivers(id, Locale.forLanguageTag(acceptLanguage));
            return ResponseEntity.ok(response);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(404)
                    .body(new ApiResponse<>("failure", e.getMessage(), null));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DriversDTO>> getDriversById(
            @PathVariable String id,
            @RequestHeader(value = "Accept-Language", defaultValue = "en") String acceptLanguage) {
        logger.info("Received request to get drivers with id: {}", id);
        try {
            ApiResponse<DriversDTO> response = driversService.getDriversById(id, Locale.forLanguageTag(acceptLanguage));
            return ResponseEntity.ok(response);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(404)
                    .body(new ApiResponse<>("failure", e.getMessage(), null));
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PaginationResponse<DriversDTO>>> searchDriverss(
            @RequestParam(required = false) String filter,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestHeader(value = "Accept-Language", defaultValue = "en") String acceptLanguage) {
        logger.info("Received request to search Driverss with filter: {}, page: {}, size: {}", filter, page, size);
        return ResponseEntity.ok(driversService.searchDriverss(filter, page, size, Locale.forLanguageTag(acceptLanguage)));
    }
}
