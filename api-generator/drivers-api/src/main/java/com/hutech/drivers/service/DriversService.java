package com.hutech.drivers.service;

import com.hutech.commons.dto.ApiResponse;
import com.hutech.commons.dto.PaginationResponse;
import com.hutech.drivers.dto.DriversDTO;
import java.util.Locale;

public interface DriversService {
    ApiResponse<DriversDTO> createDrivers(DriversDTO driversDTO, Locale locale);
    ApiResponse<DriversDTO> updateDrivers(String id, DriversDTO driversDTO, Locale locale);
    ApiResponse<DriversDTO> patchDrivers(String id, DriversDTO driversDTO, Locale locale);
    ApiResponse<Void> deleteDrivers(String id, Locale locale);
    ApiResponse<DriversDTO> getDriversById(String id, Locale locale);
    ApiResponse<PaginationResponse<DriversDTO>> searchDriverss(String filter, int page, int size, Locale locale);
}
