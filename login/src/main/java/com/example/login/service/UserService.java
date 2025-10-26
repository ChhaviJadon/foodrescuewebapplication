package com.example.login.Service;

import com.example.login.Model.User;
import com.example.login.Model.Admin;
import com.example.login.Repository.UserRepository;
import com.example.login.Repository.AdminRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private AdminRepository hotelRepository;

    public void saveUser(User user) {
        userRepository.save(user);
    }

    public void saveHotel(Admin hotel) {
        hotelRepository.save(hotel);
    }

    public User loginUser(String email, String password) {
        Optional<User> user = userRepository.findByEmail(email);
        return user.filter(u -> u.getPassword().equals(password)).orElse(null);
    }

    public Admin loginHotel(String email, String password) {
        Optional<Admin> hotel = hotelRepository.findByEmail(email);
        return hotel.filter(h -> h.getPassword().equals(password)).orElse(null);
    }
}

