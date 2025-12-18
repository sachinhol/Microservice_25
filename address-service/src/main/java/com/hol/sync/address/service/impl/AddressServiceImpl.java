package com.hol.sync.address.service.impl;

import com.hol.sync.address.controller.AddressController;
import com.hol.sync.address.entity.Address;
import com.hol.sync.address.repository.AddressRepository;
import com.hol.sync.address.request.CreateAddressRequest;
import com.hol.sync.address.response.AddressResponse;
import com.hol.sync.address.service.AddressService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AddressServiceImpl implements AddressService {

    Logger logger = LoggerFactory.getLogger(AddressServiceImpl.class);

    @Autowired
    AddressRepository addressRepository;

    @Override
    public AddressResponse addAddress(CreateAddressRequest createAddressRequest) {
        logger.info("addAddress called");
        if(createAddressRequest == null){
            throw new RuntimeException("Invalid Reques");
        }
        Address address = new Address();
        address.setCity(createAddressRequest.getCity());
        address.setStreet(createAddressRequest.getStreet());
        Address savedAddress =  addressRepository.save(address);
        logger.info("Address saved successfully");

        AddressResponse addressResponse = new AddressResponse();
        addressResponse.setAddressId(savedAddress.getId());
        addressResponse.setCity(savedAddress.getCity());
        addressResponse.setStreet(savedAddress.getStreet());
        logger.info("Address response created with id : {}",addressResponse.getAddressId());
        return addressResponse;
    }

    @Override
    public AddressResponse getAddress(long id) {

      Address address = addressRepository.getReferenceById((int) id);
     // if (address ==null) throw  new RuntimeException("No Address found");

      AddressResponse addressResponse = new AddressResponse(address.getId(), address.getStreet(), address.getCity());
      logger.info("Address found for id : {}", id);
      return addressResponse;
    }
}
