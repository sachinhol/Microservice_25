package com.holsync.student.client;

import com.holsync.student.config.AddressFeignConfig;
import com.holsync.student.request.AddressRequest;
import com.holsync.student.response.AddressResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "api-gateway",
        configuration = AddressFeignConfig.class
)
public interface AddressClient {

    @PostMapping("/api/address/add")
    AddressResponse addAddress(@RequestBody AddressRequest createAddressRequest);

    @GetMapping("/api/address/getById/{id}")
    AddressResponse getAddress(@PathVariable long id);

}
