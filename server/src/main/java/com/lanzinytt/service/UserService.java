package com.lanzinytt.service;

import com.lanzinytt.dto.UserDTO;
import com.lanzinytt.entity.User;

public interface UserService {

    User login(UserDTO loginDTO);

    User register(UserDTO userDTO);
    

}
