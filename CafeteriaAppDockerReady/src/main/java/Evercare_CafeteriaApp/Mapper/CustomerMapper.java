package Evercare_CafeteriaApp.Mapper;

import Evercare_CafeteriaApp.DTO.CustomerDtoPackage.CustomerDTO;
import Evercare_CafeteriaApp.DTO.CustomerDtoPackage.CustomerRegisterDTO;
import Evercare_CafeteriaApp.Model.Customer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;

@Mapper(componentModel = "spring")
public interface CustomerMapper {

    public static final CustomerMapper INSTANCE = Mappers.getMapper(CustomerMapper.class);

    @Mappings({
            @Mapping(target = "role", source = "role.roleName"),
            @Mapping(target = "verified", source = "verified"),
            @Mapping(target = "createdDate", source = "createdDate"),
            @Mapping(target = "lastActionTime", source = "lastActionTime")
    })
    CustomerDTO toDTO(Customer customer);

    @Mappings({
            @Mapping(target = "id", source = "id"),
            @Mapping(target = "role", ignore = true),
            @Mapping(target = "balance", constant = "0.0"),
            @Mapping(target = "locked", constant = "true"),
            @Mapping(target = "blocked", constant = "false"),
            @Mapping(target = "hideBalance", constant = "false"),
            @Mapping(target = "verified", constant = "false"),
            @Mapping(target = "lastActionTime", expression = "java(java.time.LocalDateTime.now())"),
            @Mapping(target = "orders", ignore = true),
            @Mapping(target = "transactions", ignore = true),
            @Mapping(target = "createdDate", expression = "java(java.time.LocalDateTime.now())")
    })
    Customer toEntity(CustomerRegisterDTO customerRegisterDTO);
}