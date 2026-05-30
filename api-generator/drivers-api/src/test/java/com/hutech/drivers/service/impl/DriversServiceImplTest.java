package com.hutech.drivers.service.impl;

import com.hutech.commons.dto.ApiResponse;
import com.hutech.drivers.dto.DriversDTO;
import com.hutech.drivers.entity.Drivers;
import com.hutech.drivers.repository.DriversRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.modelmapper.ModelMapper;
import org.springframework.context.MessageSource;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class DriversServiceImplTest {
    @Mock
    private DriversRepository driversRepository;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private MessageSource messageSource;

    @InjectMocks
    private DriversServiceImpl driversService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCreateDrivers() {
        DriversDTO driversDTO = new DriversDTO();
        Drivers drivers = new Drivers();
        Drivers savedDrivers = new Drivers();
        when(modelMapper.map(driversDTO, Drivers.class)).thenReturn(drivers);
        when(driversRepository.save(drivers)).thenReturn(savedDrivers);
        when(modelMapper.map(savedDrivers, DriversDTO.class)).thenReturn(driversDTO);
        when(messageSource.getMessage("drivers.created", null, Locale.ENGLISH)).thenReturn("Created");

        ApiResponse<DriversDTO> response = driversService.createDrivers(driversDTO, Locale.ENGLISH);

        assertEquals("success", response.getStatus());
        verify(driversRepository, times(1)).save(drivers);
    }
}
