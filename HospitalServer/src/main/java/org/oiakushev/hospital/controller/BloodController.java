package org.oiakushev.hospital.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.oiakushev.hospital.dto.BloodRequest;
import org.oiakushev.hospital.dto.BloodResponse;
import org.oiakushev.hospital.service.BloodService;
import org.oiakushev.hospital.service.PersonalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/blood")
public class BloodController {
    @Autowired
    private BloodService bloodService;

    @Autowired
    private PersonalService personalService;

    @RequestMapping(value = "", method = RequestMethod.GET)
    public Page<BloodResponse> findByPersonalId(@RequestParam(name="page", defaultValue = "0") Integer page,
                                                @RequestParam(name="size", defaultValue = "10") Integer size,
                                                HttpServletRequest request) {
        return bloodService.findByPersonalId(
                personalService.findByUsername(request.getUserPrincipal().getName()).getId(),
                PageRequest.of(page, size));
    }

    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public BloodResponse getById(@PathVariable Long id) {
        return bloodService.getById(id);
    }

    @RequestMapping(value = "", method = RequestMethod.POST)
    public BloodResponse add(@RequestBody BloodRequest bloodRequest, HttpServletRequest request) {
        return bloodService.add(
                bloodRequest,
                personalService.findByUsername(request.getUserPrincipal().getName()).getId());
    }

    @RequestMapping(value = "/patients/{id}", method = RequestMethod.GET)
    public Page<BloodResponse> findByPatientId(@RequestParam(name="page", defaultValue = "0") Integer page,
                                               @RequestParam(name="size", defaultValue = "10") Integer size,
                                               @PathVariable Long id) {
        return bloodService.findByPatientId(id, PageRequest.of(page, size));
    }
}
