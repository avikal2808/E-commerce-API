package com.ecommerce.api.service;

import com.ecommerce.api.dto.UserDto;
import java.util.List;
 
public interface UserService {
    List<UserDto> getAllUsers();
    UserDto getUserById(Long id);
} 