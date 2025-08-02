package com.ecommerce.api.service.impl;

import com.ecommerce.api.service.UserService;
import com.ecommerce.api.dto.UserDto;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {
    @Override
    public List<UserDto> getAllUsers() { return List.of(); }
    @Override
    public UserDto getUserById(Long id) { return null; }
} 