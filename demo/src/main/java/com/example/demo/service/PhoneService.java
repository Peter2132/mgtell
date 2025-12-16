package com.example.demo.service;

import com.example.demo.dto.PhoneDto;
import com.example.demo.model.Brand;
import com.example.demo.model.Category;
import com.example.demo.model.Phone;
import com.example.demo.repository.BrandRepository;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.PhoneRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PhoneService {
    private final PhoneRepository phoneRepository;
    private final BrandRepository brandRepository;
    private final CategoryRepository categoryRepository;

    public List<Phone> getAllPhones() {
        return phoneRepository.findAll();
    }

    public Phone getPhoneById(Long id) {
        return phoneRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Телефон не найден"));
    }

    @Transactional
    public Phone createPhone(PhoneDto phoneDto) {
        Brand brand = brandRepository.findById(phoneDto.getBrandId())
                .orElseThrow(() -> new RuntimeException("Бренд не найден"));

        Category category = categoryRepository.findById(phoneDto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Категория не найдена"));

        Phone phone = new Phone();
        phone.setModel(phoneDto.getModel());
        phone.setPrice(phoneDto.getPrice());
        phone.setColor(phoneDto.getColor());
        phone.setStorage(phoneDto.getStorage());
        phone.setRam(phoneDto.getRam());
        phone.setScreenSize(phoneDto.getScreenSize());
        phone.setCamera(phoneDto.getCamera());
        phone.setBattery(phoneDto.getBattery());
        phone.setProcessor(phoneDto.getProcessor());
        phone.setOs(phoneDto.getOs());
        phone.setStock(phoneDto.getStock());
        phone.setBrand(brand);
        phone.setCategory(category);

        return phoneRepository.save(phone);
    }

    @Transactional
    public Phone updatePhone(Long id, PhoneDto phoneDto) {
        Phone phone = getPhoneById(id);
        Brand brand = brandRepository.findById(phoneDto.getBrandId())
                .orElseThrow(() -> new RuntimeException("Бренд не найден"));

        Category category = categoryRepository.findById(phoneDto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Категория не найдена"));

        phone.setModel(phoneDto.getModel());
        phone.setPrice(phoneDto.getPrice());
        phone.setColor(phoneDto.getColor());
        phone.setStorage(phoneDto.getStorage());
        phone.setRam(phoneDto.getRam());
        phone.setScreenSize(phoneDto.getScreenSize());
        phone.setCamera(phoneDto.getCamera());
        phone.setBattery(phoneDto.getBattery());
        phone.setProcessor(phoneDto.getProcessor());
        phone.setOs(phoneDto.getOs());
        phone.setStock(phoneDto.getStock());
        phone.setBrand(brand);
        phone.setCategory(category);

        return phoneRepository.save(phone);
    }

    @Transactional
    public void deletePhone(Long id) {
        phoneRepository.deleteById(id);
    }

    public List<Phone> searchPhones(String query) {
        return phoneRepository.findByModelContainingIgnoreCase(query);
    }

    public List<Phone> getPhonesByBrand(Long brandId) {
        return phoneRepository.findByBrandId(brandId);
    }

    public List<Phone> getPhonesByCategory(Long categoryId) {
        return phoneRepository.findByCategoryId(categoryId);
    }

    public List<Phone> getAvailablePhones() {
        return phoneRepository.findByStockGreaterThan(0);
    }
}