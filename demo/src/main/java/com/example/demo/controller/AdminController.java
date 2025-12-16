package com.example.demo.controller;

import com.example.demo.dto.PhoneDto;
import com.example.demo.model.*;
import com.example.demo.repository.BrandRepository;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.service.PhoneService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final PhoneService phoneService;
    private final BrandRepository brandRepository;
    private final CategoryRepository categoryRepository;

    @GetMapping("/phones")
    public String managePhones(Model model) {
        List<Phone> phones = phoneService.getAllPhones();
        model.addAttribute("phones", phones);
        return "admin/phones";
    }

    @GetMapping("/users")
    public String manageUsers(Model model) {
        return "admin/users";
    }


    @GetMapping("/phones/new")
    public String newPhoneForm(Model model) {
        List<Brand> brands = brandRepository.findAll();
        List<Category> categories = categoryRepository.findAll();

        model.addAttribute("phoneDto", new PhoneDto());
        model.addAttribute("brands", brands);
        model.addAttribute("categories", categories);
        model.addAttribute("isNew", true);

        return "admin/phone-form";
    }


    @GetMapping("/phones/edit/{id}")
    public String editPhoneForm(@PathVariable Long id, Model model) {
        Phone phone = phoneService.getPhoneById(id);
        List<Brand> brands = brandRepository.findAll();
        List<Category> categories = categoryRepository.findAll();


        PhoneDto phoneDto = new PhoneDto();
        phoneDto.setId(phone.getId());
        phoneDto.setModel(phone.getModel());
        phoneDto.setPrice(phone.getPrice());
        phoneDto.setColor(phone.getColor());
        phoneDto.setStorage(phone.getStorage());
        phoneDto.setRam(phone.getRam());
        phoneDto.setScreenSize(phone.getScreenSize());
        phoneDto.setCamera(phone.getCamera());
        phoneDto.setBattery(phone.getBattery());
        phoneDto.setProcessor(phone.getProcessor());
        phoneDto.setOs(phone.getOs());
        phoneDto.setStock(phone.getStock());
        phoneDto.setBrandId(phone.getBrand().getId());
        phoneDto.setCategoryId(phone.getCategory().getId());

        model.addAttribute("phone", phone);
        model.addAttribute("phoneDto", phoneDto);
        model.addAttribute("brands", brands);
        model.addAttribute("categories", categories);
        model.addAttribute("isNew", false);

        return "admin/phone-form";
    }


    @PostMapping("/phones/save")
    public String savePhone(@ModelAttribute PhoneDto phoneDto,
                            RedirectAttributes redirectAttributes) {
        try {
            if (phoneDto.getId() == null) {
                phoneService.createPhone(phoneDto);
                redirectAttributes.addFlashAttribute("success", "Телефон успешно добавлен!");
            } else {

                phoneService.updatePhone(phoneDto.getId(), phoneDto); // Используем id из DTO
                redirectAttributes.addFlashAttribute("success", "Телефон успешно обновлен!");
            }
            return "redirect:/admin/phones";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при сохранении телефона: " + e.getMessage());
            return phoneDto.getId() == null ?
                    "redirect:/admin/phones/new" :
                    "redirect:/admin/phones/edit/" + phoneDto.getId();
        }
    }

    @PostMapping("/phones/delete/{id}")
    public String deletePhone(@PathVariable Long id,
                              RedirectAttributes redirectAttributes) {
        try {
            phoneService.deletePhone(id);
            redirectAttributes.addFlashAttribute("success", "Телефон успешно удален!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при удалении телефона: " + e.getMessage());
        }
        return "redirect:/admin/phones";
    }
}