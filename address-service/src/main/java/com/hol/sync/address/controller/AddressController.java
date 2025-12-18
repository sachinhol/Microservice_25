package com.hol.sync.address.controller;

import com.hol.sync.address.request.CreateAddressRequest;
import com.hol.sync.address.response.AddressResponse;
import com.hol.sync.address.service.AddressService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/address")
@RefreshScope
public class AddressController {

    Logger logger = LoggerFactory.getLogger(AddressController.class);
    private AddressService addressService;

    @Value("${address.test}")
    private String configTest;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    @GetMapping
    public String test(){
        return configTest;
    }

    @PreAuthorize("hasRole('admin') or hasRole('student')")
    @GetMapping("/getById/{id}")
    public ResponseEntity<AddressResponse> getAddress(@PathVariable long id){

        logger.info("Getting address for Id : {}", id);
        AddressResponse address = addressService.getAddress(id);
        return new ResponseEntity<>(address,HttpStatus.OK);
    }

    @PreAuthorize("hasRole('admin')")
    @PostMapping("/add")
    public ResponseEntity<AddressResponse>addAddress(@RequestBody CreateAddressRequest createAddressRequest){
        logger.info("Create address request called : {} ",createAddressRequest);
        AddressResponse addressResponse = addressService.addAddress(createAddressRequest);
        return new ResponseEntity<>(addressResponse, HttpStatus.CREATED);
    }
}
