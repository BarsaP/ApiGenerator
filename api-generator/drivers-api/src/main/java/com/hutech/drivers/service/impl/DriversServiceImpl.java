package com.hutech.drivers.service.impl;

import com.hutech.commons.dto.ApiResponse;
import com.hutech.commons.dto.PaginationResponse;
import com.hutech.commons.exception.ResourceNotFoundException;
import com.hutech.drivers.dto.DriversDTO;
import com.hutech.drivers.entity.Drivers;
import com.hutech.drivers.repository.DriversRepository;
import com.hutech.drivers.service.DriversService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DriversServiceImpl implements DriversService {
    private static final Logger logger = LoggerFactory.getLogger(DriversServiceImpl.class);
    private final DriversRepository driversRepository;
    private final ModelMapper modelMapper;
    private final MessageSource messageSource;

    @Override
    public ApiResponse<DriversDTO> createDrivers(DriversDTO driversDTO, Locale locale) {
        logger.info("Creating new drivers");
        Drivers drivers = modelMapper.map(driversDTO, Drivers.class);
        Drivers savedDrivers = driversRepository.save(drivers);
        DriversDTO result = modelMapper.map(savedDrivers, DriversDTO.class);
        return new ApiResponse<>("success", messageSource.getMessage("drivers.created", new Object[]{result.getId()}, locale), result);
    }

    @Override
    public ApiResponse<DriversDTO> updateDrivers(String id, DriversDTO driversDTO, Locale locale) {
        logger.info("Updating drivers with id: {}", id);
        Drivers drivers = driversRepository.findById(id)
                .filter(d -> !d.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageSource.getMessage("drivers.notfound", new Object[]{id}, locale)));
  modelMapper.map(driversDTO, drivers);
  drivers.setId(id);  // Ensure ID is preserved
  Drivers updatedDrivers = driversRepository.save(drivers);
  DriversDTO result = modelMapper.map(updatedDrivers, DriversDTO.class);
  return new ApiResponse<>("success", messageSource.getMessage("drivers.updated", new Object[]{id}, locale), result);
    }

    @Override
    public ApiResponse<DriversDTO> patchDrivers(String id, DriversDTO driversDTO, Locale locale) {
        logger.info("Patching Drivers with id: {}", id);
        Drivers drivers = driversRepository.findById(id)
                .filter(d -> !d.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageSource.getMessage("drivers.notfound", new Object[]{id}, locale)));
        modelMapper.getConfiguration().setPropertyCondition(ctx -> ctx.getSource() != null);
        modelMapper.map(driversDTO, drivers);
        Drivers updatedDrivers = driversRepository.save(drivers);
        DriversDTO result = modelMapper.map(updatedDrivers, DriversDTO.class);
        return new ApiResponse<>("success", messageSource.getMessage("drivers.updated", new Object[]{id}, locale), result);
    }

    @Override
    public ApiResponse<Void> deleteDrivers(String id, Locale locale) {
        logger.info("Deleting Drivers with id: {}", id);
        Drivers drivers = driversRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageSource.getMessage("drivers.notfound", new Object[]{id}, locale)));
        drivers.setDeleted(true);
        driversRepository.save(drivers);
        return new ApiResponse<>("success", messageSource.getMessage("drivers.deleted", new Object[]{id}, locale), null);
    }

    @Override
    public ApiResponse<DriversDTO> getDriversById(String id, Locale locale) {
        logger.info("Retrieving Drivers with id: {}", id);
        Drivers drivers = driversRepository.findById(id)
                .filter(d -> !d.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageSource.getMessage("drivers.notfound", new Object[]{id}, locale)));
        DriversDTO result = modelMapper.map(drivers, DriversDTO.class);
        return new ApiResponse<>("success", messageSource.getMessage("drivers.retrieved", new Object[]{id}, locale), result);
    }

    @Override
    public ApiResponse<PaginationResponse<DriversDTO>> searchDriverss(String filter, int page, int size, Locale locale) {
        logger.info("Searching driverss with filter: {}, page: {}, size: {}", filter, page, size);
        Page<Drivers> driversPage = driversRepository.findByDeletedFalse(PageRequest.of(page, size));
        List<DriversDTO> driversDTOs = driversPage.getContent().stream()
                .filter(d -> !d.isDeleted())
                .map(drivers -> modelMapper.map(drivers, DriversDTO.class))
                .collect(Collectors.toList());
        PaginationResponse<DriversDTO> response = new PaginationResponse<>();
        response.setContent(driversDTOs);
        response.setPage(driversPage.getNumber());
        response.setSize(driversPage.getSize());
        response.setTotalElements(driversPage.getTotalElements());
        response.setTotalPages(driversPage.getTotalPages());
        return new ApiResponse<>("success", messageSource.getMessage("driverss.retrieved", null, locale), response);
    }
}
