package com.restaurant.ss07_bai04.controller;

import com.restaurant.ss07_bai04.model.Food;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/merchant/food")
public class FoodController {

    private static final List<Food> foodList = new ArrayList<>();

    @ModelAttribute("categories")
    public List<String> populateCategories () {
        return Arrays.asList("Món chính", "Đồ uống", "Tráng miệng", "Topping");
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("food", new Food());
        return "food-add";
    }

    @PostMapping("/add")
    public String addFood(@ModelAttribute("food") Food food,
                          @RequestParam("image") MultipartFile file,
                          RedirectAttributes redirectAttributes) {

        if (food.getPrice() < 0) {
            redirectAttributes.addAttribute("error", "Giá tiền phải lớn hơn 0");
            return "redirect:/merchant/food/add";
        }

        if (file.isEmpty()){
            redirectAttributes.addAttribute("error", "Hình ảnh không được trống");
            return "redirect:/merchant/food/add";
        }

        if (file.getSize() > 2 * 1024 * 1024){
            redirectAttributes.addAttribute("error", "Hình ảnh không được quá 2MB");
            return "redirect:/merchant/food/add";
        }

        String lowerCaseFileName = file.getOriginalFilename().toLowerCase();
        if (!lowerCaseFileName.endsWith(".jpg") &&
                !lowerCaseFileName.endsWith(".jpeg") &&
                !lowerCaseFileName.endsWith(".png")) {
            redirectAttributes.addAttribute("error", "Chỉ hỗ trợ định dạng .jpg, .jpeg, .png!");
            return "food-add";
        }

        try {
            String originalFileName = file.getOriginalFilename();
            String extension = originalFileName.substring(originalFileName.lastIndexOf("."));
            String uniqueFileName = UUID.randomUUID().toString() + "_" + System.currentTimeMillis() + extension;

            String uploadDirPath = "C:/RikkeiFood_Temp/";
            File destination = new File(uploadDirPath + uniqueFileName);
            file.transferTo(destination);
            food.setImageUrl(destination.getAbsolutePath());
            foodList.add(food);

            redirectAttributes.addAttribute("message", "Thêm món ăn thành công");

            System.out.println("=========================================");
            System.out.println("[Thành công] Đã thêm món ăn mới: " + food.getName());
            System.out.println("Tổng số món ăn hiện có trong bộ nhớ: " + foodList.size());
            System.out.println("=========================================");

            int foodIndex = foodList.size() - 1;
            return "redirect:/merchant/food/detail?id=" +foodIndex;

        }catch (Exception e){
            redirectAttributes.addAttribute("error", "Lỗi lưu file: " +e.getMessage());
            return "redirect:/merchant/food/add";
        }
    }

    @GetMapping("/detail")
    public String showFoodDetail (@RequestParam("id") int id, Model model
    ){
        if (id >= 0 && id < foodList.size()){
            model.addAttribute("food", foodList.get(id));
            return "food-detail";
        }
        return "redirect:/merchant/food/add";
    }
}
