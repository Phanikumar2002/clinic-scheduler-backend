package com.example.service;

import com.example.dto.DoctorRequest;
import com.example.dto.HolidayRequest;
import com.example.dto.ResourceRequest;
import com.example.model.Doctor;
import com.example.model.Holiday;
import com.example.model.Resource;
import com.example.model.ResourceType;
import com.example.repository.DoctorRepository;
import com.example.repository.HolidayRepository;
import com.example.repository.ResourceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class AdminService {

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private ResourceRepository resourceRepository;

    @Autowired
    private HolidayRepository holidayRepository;

    // ===== Doctors =====

    public Doctor createDoctor(DoctorRequest req) {
        Doctor d = new Doctor();
        d.setName(req.getName());
        d.setSpecialization(req.getSpecialization());
        d.setWorkStartTime(LocalTime.parse(req.getWorkStartTime())); // "HH:mm"
        d.setWorkEndTime(LocalTime.parse(req.getWorkEndTime()));     // "HH:mm"
        d.setActive(true);
        Long id = doctorRepository.save(d);
        d.setId(id);
        return d;
    }

    public List<Doctor> listDoctors() {
        return doctorRepository.findAllActive();
    }

    // ===== Resources =====

    public Resource createResource(ResourceRequest req) {
        Resource r = new Resource();
        r.setName(req.getName());
        r.setType(ResourceType.valueOf(req.getType())); // must be ROOM or EQUIPMENT
        r.setActive(true);
        Long id = resourceRepository.save(r);
        r.setId(id);
        return r;
    }

    public List<Resource> listResources() {
        return resourceRepository.findAllActive();
    }

    // ===== Holidays =====

    public Holiday createHoliday(HolidayRequest req) {
        LocalDate date = LocalDate.parse(req.getDate()); // yyyy-MM-dd
        if (holidayRepository.existsByDate(date)) {
            throw new RuntimeException("Holiday already exists for " + date);
        }
        Holiday h = new Holiday();
        h.setDate(date);
        h.setDescription(req.getDescription());
        Long id = holidayRepository.save(h);
        h.setId(id);
        return h;
    }

    public List<Holiday> listHolidays() {
        return holidayRepository.findAll();
    }

    public void deleteHoliday(Long id) {
        holidayRepository.deleteById(id);
    }
}
