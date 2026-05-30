package com.hutech.drivers.repository;

import com.hutech.drivers.entity.Drivers;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface DriversRepository extends MongoRepository<Drivers, String> {
     Page<Drivers> findByDeletedFalse(Pageable pageable);
}
