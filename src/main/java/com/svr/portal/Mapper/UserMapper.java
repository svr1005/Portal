package com.svr.portal.Mapper;

import com.svr.portal.DTO.UserRequest;
import com.svr.portal.DTO.UserResponse;
import com.svr.portal.Model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface UserMapper {

    @Mapping(source="age", target="yearsOld")
    UserResponse UserToUserResponse(User user);

    @Mapping(source="yearsOld", target="age")
    User UserRequestToUser(UserRequest userRequest);
}
