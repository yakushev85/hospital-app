package org.oiakushev.hospital.service;

import jakarta.servlet.http.HttpServletRequest;
import org.oiakushev.hospital.dto.ChangePasswordRequest;
import org.oiakushev.hospital.dto.PersonalRequest;
import org.oiakushev.hospital.model.Personal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PersonalService {
    Page<Personal> getAll(Pageable pageable);
    Personal getById(Long id);
    Personal add(PersonalRequest value);
    Personal update(Long value, PersonalRequest personalRequest);
    boolean isEmpty();
    void createAdmin();
    Personal findByUsername(String username);
    void changePassword(ChangePasswordRequest changePasswordRequest, HttpServletRequest request);
    List<Personal> search(String searchText);
}
