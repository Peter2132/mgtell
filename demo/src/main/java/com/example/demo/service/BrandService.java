package com.example.demo.service;

import com.example.demo.dto.BrandDto;
import com.example.demo.model.Brand;
import com.example.demo.repository.BrandRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BrandService {
    private final BrandRepository brandRepository;

    public List<Brand> getAllBrands() {
        return brandRepository.findAll();
    }

    public Brand getBrandById(Long id) {
        return brandRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Бренд не найден"));
    }

    @Transactional
    public Brand createBrand(BrandDto brandDto) {

        if (brandRepository.findByName(brandDto.getName()).isPresent()) {
            throw new RuntimeException("Бренд с таким названием уже существует");
        }

        Brand brand = new Brand();
        brand.setName(brandDto.getName());
        brand.setCountry(brandDto.getCountry());
        brand.setDescription(brandDto.getDescription());

        return brandRepository.save(brand);
    }

    @Transactional
    public Brand updateBrand(Long id, BrandDto brandDto) {
        Brand brand = getBrandById(id);

        if (!brand.getName().equals(brandDto.getName()) &&
                brandRepository.findByName(brandDto.getName()).isPresent()) {
            throw new RuntimeException("Бренд с таким названием уже существует");
        }

        brand.setName(brandDto.getName());
        brand.setCountry(brandDto.getCountry());
        brand.setDescription(brandDto.getDescription());

        return brandRepository.save(brand);
    }

    @Transactional
    public void deleteBrand(Long id) {
        Brand brand = getBrandById(id);


        if (brand.getPhones() != null && !brand.getPhones().isEmpty()) {
            throw new RuntimeException("Нельзя удалить бренд, к которому привязаны телефоны");
        }

        brandRepository.deleteById(id);
    }

    public long getTotalBrands() {
        return brandRepository.count();
    }

    public List<Brand> getTopBrandsByPhoneCount() {

        return brandRepository.findAll();
    }
}