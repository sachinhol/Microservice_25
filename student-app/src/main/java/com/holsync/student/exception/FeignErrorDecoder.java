package com.holsync.student.exception;

import feign.Response;
import feign.codec.ErrorDecoder;

public class FeignErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder defaultDecoder = new Default();

    @Override
    public Exception decode(String method, Response response) {
        int statusCode = response.status();

        if (statusCode == 400){
            return new AddressNotFoundException("Address Not found");
        }
        if(statusCode >= 500){
            return new AddressServiceException("Address service failed");
        }
        return defaultDecoder.decode(method, response);
    }
}
