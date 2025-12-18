package com.hol.sync.address.service;

import com.hol.sync.address.entity.Address;
import com.hol.sync.address.request.CreateAddressRequest;
import com.hol.sync.address.response.AddressResponse;

public interface AddressService {

    public AddressResponse addAddress(CreateAddressRequest createAddressRequest);

    public AddressResponse getAddress(long id);
}
