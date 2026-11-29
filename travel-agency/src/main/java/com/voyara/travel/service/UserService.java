package com.voyara.travel.service;

import com.voyara.travel.dto.Forms.PasswordForm;
import com.voyara.travel.dto.Forms.ProfileForm;
import com.voyara.travel.dto.Forms.RegisterForm;
import com.voyara.travel.entity.Role;
import com.voyara.travel.entity.User;
import com.voyara.travel.repository.RoleRepository;
import com.voyara.travel.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder encoder;

    public UserService(UserRepository users, RoleRepository roles, PasswordEncoder encoder) {
        this.users = users;
        this.roles = roles;
        this.encoder = encoder;
    }

    @Transactional
    public User register(RegisterForm form) {
        String email = form.getEmail().trim().toLowerCase();
        if (users.existsByEmail(email)) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }
        if (!form.getPassword().equals(form.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match.");
        }
        Role role = roles.findByName(Role.USER).orElseThrow(() -> new IllegalStateException("USER role missing"));
        User user = new User();
        user.setEmail(email);
        user.setPassword(encoder.encode(form.getPassword()));
        user.setFullName(form.getFullName().trim());
        user.setPhone(form.getPhone());
        user.setRole(role);
        return users.save(user);
    }

    @Transactional(readOnly = true)
    public User byEmail(String email) {
        return users.findByEmail(email).orElse(null);
    }

    @Transactional(readOnly = true)
    public User byId(Long id) {
        return users.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    @Transactional
    public void updateProfile(User user, ProfileForm form) {
        user.setFullName(form.getFullName().trim());
        user.setPhone(form.getPhone() == null ? "" : form.getPhone().trim());
        users.save(user);
    }

    @Transactional
    public void changePassword(User user, PasswordForm form) {
        if (!encoder.matches(form.getCurrentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }
        if (!form.getNewPassword().equals(form.getConfirmPassword())) {
            throw new IllegalArgumentException("New passwords do not match.");
        }
        user.setPassword(encoder.encode(form.getNewPassword()));
        users.save(user);
    }

    @Transactional(readOnly = true)
    public Page<User> all(Pageable pageable) {
        return users.findAllByOrderByCreatedAtDesc(pageable);
    }

    @Transactional
    public void setEnabled(Long id, boolean enabled) {
        User user = byId(id);
        user.setEnabled(enabled);
        users.save(user);
    }

    @Transactional
    public void setRole(Long id, String roleName) {
        User user = byId(id);
        Role role = roles.findByName(roleName).orElseThrow(() -> new IllegalArgumentException("Unknown role"));
        user.setRole(role);
        users.save(user);
    }

    @Transactional(readOnly = true)
    public long count() {
        return users.count();
    }
}
