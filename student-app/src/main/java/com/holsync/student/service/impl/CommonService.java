package com.holsync.student.service.impl;

import com.holsync.student.client.AddressClient;
import com.holsync.student.request.AddressRequest;
import com.holsync.student.response.AddressResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CommonService {

    @Autowired
    AddressClient addressClient;

    int count =1;


    Logger logger = LoggerFactory.getLogger(CommonService.class);
    @CircuitBreaker(name = "addressService", fallbackMethod = "addressFallback")
    public AddressResponse getStudentAddressById(long addressId) {
        logger.info("Making actual call to Address Service for ID: {} and calling count : {}", addressId,count++);
        return addressClient.getAddress(addressId);
    }

    public AddressResponse addressFallback(long addressId, Throwable t) {
        logger.error("Fallback triggered for Address ID: {} due to: {}", addressId, t.getMessage());
        return new AddressResponse(0, "Service Down (Fallback)", "Service Down (Fallback)");
    }

    public AddressResponse addAddress(AddressRequest addressRequest){
       return addressClient.addAddress(addressRequest);
    }
}
