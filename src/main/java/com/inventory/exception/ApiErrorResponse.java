package com.inventory.exception;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Map;

@Data // for getters, setters, toString, equals, hashCode
@NoArgsConstructor // for a default constructor
@AllArgsConstructor //for a constructor with all fields
public class ApiErrorResponse {

    private int errorCode;
    private String errorMessage;
    private Map<String, Object> errorDetails;

}