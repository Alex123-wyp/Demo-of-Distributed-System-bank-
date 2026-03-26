package com.eazybytes.message.dto;


/**
 *
 * @param accountNumber
 * @param name
 * @param email
 * @param mobileNumber
 *
 *
 *  //Once the object of this record is created, it cannot be modified. It is immutable.
 *  It is final and cannot be extended. It is a concise way to create a class that is primarily used to hold data.
 *  It automatically generates the constructor, getters, equals(), hashCode(), and toString() methods based on the fields defined in the record.
 *  In this case, since there are no fields defined, it will generate a default constructor and the other methods will be based on the absence of fields.
 */
public record AccountsMsgDto(Long accountNumber, String name, String email, String mobileNumber) {

}
