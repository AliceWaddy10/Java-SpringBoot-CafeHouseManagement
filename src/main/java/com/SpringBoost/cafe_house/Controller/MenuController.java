package com.SpringBoost.cafe_house.Controller;

import com.SpringBoost.cafe_house.Model.MenuBean;
import com.SpringBoost.cafe_house.Repository.MenuRepo;
import com.SpringBoost.cafe_house.Service.InventoryService;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.imageio.ImageIO;

import org.apache.tika.io.TikaInputStream;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.sax.BodyContentHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/menu")
public class MenuController {
    @Value("${file.upload-dir:uploads}")
    private String UPLOAD_DIR;

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB

    @Autowired
    private MenuRepo menuRepo;
    
    @Autowired
    private InventoryService inventoryService;

    // Show add menu form with pre-selected category
    @GetMapping("/add")
    public String showAddMenuForm(@RequestParam("categoryId") int categoryId, Model model) {
        MenuBean menu = new MenuBean();
        menu.setCategory(categoryId); // prelink to category
        model.addAttribute("menu", menu);
        // You might need to add categories and ingredients to the model
        // model.addAttribute("categories", menuRepo.getAllCategories());
        // model.addAttribute("allIngredients", inventoryService.getAllIngredients());
        return "menu-add"; // Thymeleaf page
    }

    // Handle form submission - UPDATED with better file handling
    @PostMapping("/add")
    public String addMenuItem(@ModelAttribute MenuBean menu, 
                            RedirectAttributes redirectAttributes, 
                            @RequestParam("photos") MultipartFile file) {
        
        try {
            // Check if menu name already exists
            if (menuRepo.existsByName(menu.getName())) {
                redirectAttributes.addFlashAttribute("errorMsg", 
                    "Menu name already exists! Please use a different name.");
                return "redirect:/menu/add?categoryId=" + menu.getCategory();
            }

            // Validate file
            if (file == null || file.isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMsg", "Please select an image file.");
                return "redirect:/menu/add?categoryId=" + menu.getCategory();
            }

            // Check file size
            if (file.getSize() > MAX_FILE_SIZE) {
                redirectAttributes.addFlashAttribute("errorMsg", "File too large! Maximum size is 5MB.");
                return "redirect:/menu/add?categoryId=" + menu.getCategory();
            }

            // Validate image type
            if (!isRealImage(file)) {
                redirectAttributes.addFlashAttribute("errorMsg", "Uploaded file is not a valid image!");
                return "redirect:/menu/add?categoryId=" + menu.getCategory();
            }

            // Create upload directory if it doesn't exist
            File uploadDirFile = new File(System.getProperty("user.dir"), UPLOAD_DIR);
            if (!uploadDirFile.exists()) {
                uploadDirFile.mkdirs();
                System.out.println("Created upload directory: " + uploadDirFile.getAbsolutePath());
            }

            // Generate unique filename
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String fileName = System.currentTimeMillis() + "_" + originalFilename;

            // Save file
            File dest = new File(uploadDirFile, fileName);
            try {
                file.transferTo(dest);
                System.out.println("File saved to: " + dest.getAbsolutePath());
                
                // Set photo path for database - use forward slashes for web
                menu.setPhoto("/uploads/" + fileName);
            } catch (IOException e) {
                e.printStackTrace();
                redirectAttributes.addFlashAttribute("errorMsg", "Error saving file: " + e.getMessage());
                return "redirect:/menu/add?categoryId=" + menu.getCategory();
            }

            // Save menu to database
            menuRepo.saveMenu(menu);
            redirectAttributes.addFlashAttribute("successMsg", "Menu added successfully!");
            
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("errorMsg", "Error adding menu: " + e.getMessage());
            return "redirect:/menu/add?categoryId=" + menu.getCategory();
        }
        
        return "redirect:/categories/category/" + menu.getCategory() + "/menu";
    }

    // Check menu name uniqueness endpoint for AJAX
    @GetMapping("/check-unique")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> checkMenuUnique(
            @RequestParam String name, 
            @RequestParam(required = false) Integer id) {
        
        Map<String, Object> response = new HashMap<>();
        boolean isUnique;
        
        if (id != null && id > 0) {
            isUnique = !menuRepo.existsByNameAndIdNot(name, id);
        } else {
            isUnique = !menuRepo.existsByName(name);
        }
        
        response.put("unique", isUnique);
        response.put("message", isUnique ? "Name is available" : "Menu name already exists");
        
        return ResponseEntity.ok(response);
    }

    // Edit menu form
    @GetMapping("/edit/{id}")
    public String showEditMenuForm(@PathVariable("id") int id, Model model) {
        MenuBean menu = menuRepo.getById(id);
        if (menu != null) {
            model.addAttribute("menu", menu);
            // You might need to add categories and ingredients to the model
            // model.addAttribute("categories", menuRepo.getAllCategories());
            // model.addAttribute("allIngredients", inventoryService.getAllIngredients());
            return "menu-edit";
        }
        return "redirect:/categories";
    }

    // Update menu
    @PostMapping("/update/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updateMenu(@PathVariable("id") int id,
                                                         @ModelAttribute MenuBean menu,
                                                         @RequestParam(value = "photos", required = false) MultipartFile file) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Handle file upload if new file is provided
            if (file != null && !file.isEmpty()) {
                // Validate file
                if (file.getSize() > MAX_FILE_SIZE) {
                    response.put("success", false);
                    response.put("message", "File too large! Maximum size is 5MB.");
                    return ResponseEntity.badRequest().body(response);
                }

                if (!isRealImage(file)) {
                    response.put("success", false);
                    response.put("message", "Uploaded file is not a valid image!");
                    return ResponseEntity.badRequest().body(response);
                }

                File uploadDirFile = new File(System.getProperty("user.dir"), UPLOAD_DIR);
                if (!uploadDirFile.exists()) uploadDirFile.mkdirs();

                String originalFilename = file.getOriginalFilename();
                String extension = "";
                if (originalFilename != null && originalFilename.contains(".")) {
                    extension = originalFilename.substring(originalFilename.lastIndexOf("."));
                }
                String fileName = System.currentTimeMillis() + "_" + originalFilename;

                // Save file
                File dest = new File(uploadDirFile, fileName);
                file.transferTo(dest);
                menu.setPhoto("/uploads/" + fileName);
            } else {
                // Keep existing photo
                MenuBean existingMenu = menuRepo.getById(id);
                if (existingMenu != null) {
                    menu.setPhoto(existingMenu.getPhoto());
                }
            }

            menu.setId(id);
            menuRepo.updateMenu(menu);
            
            response.put("success", true);
            response.put("message", "Menu updated successfully!");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error updating menu: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @ResponseBody
    @GetMapping("/getMenuItems")
    public List<Map<String, Object>> getMenuItems() {
        List<MenuBean> menus = menuRepo.getAllMenus();
        return menus.stream().map(menu -> {
            Map<String, Object> menuMap = new HashMap<>();
            menuMap.put("id", menu.getId());
            menuMap.put("name", menu.getName());
            menuMap.put("photo", menu.getPhoto());
            menuMap.put("price", menu.getPrice());
            menuMap.put("stock_qty", menu.getStock_qty());
            menuMap.put("category", menu.getCategory());
            // Check if menu is in stock
            boolean inStock = menuRepo.isMenuInStock(menu.getId());
            menuMap.put("inStock", inStock);
            return menuMap;
        }).collect(Collectors.toList());
    }
    
    // Endpoint for real-time stock checking
    @ResponseBody
    @GetMapping("/checkStock/{menuId}")
    public Map<String, Object> checkStock(@PathVariable Integer menuId) {
        Map<String, Object> response = new HashMap<>();
        boolean inStock = menuRepo.isMenuInStock(menuId);
        response.put("inStock", inStock);
        response.put("menuId", menuId);
        return response;
    }

    @ResponseBody
    @GetMapping("/byCategory/{id}")
    public List<Map<String, Object>> getByCategory(@PathVariable String id) {
        List<MenuBean> menus;
        if (id.equals("all")) {
            menus = menuRepo.getAllMenus(); // This now returns sorted menus (in-stock first)
        } else {
            int categoryId = Integer.parseInt(id);
            menus = menuRepo.findByCategoryId(categoryId); // This now returns sorted menus (in-stock first)
        }
        
        return menus.stream().map(menu -> {
            Map<String, Object> menuMap = new HashMap<>();
            menuMap.put("id", menu.getId());
            menuMap.put("name", menu.getName());
            menuMap.put("photo", menu.getPhoto());
            menuMap.put("price", menu.getPrice());
            menuMap.put("stock_qty", menu.getStock_qty());
            menuMap.put("category", menu.getCategory());
            // Check if menu is in stock
            boolean inStock = menuRepo.isMenuInStock(menu.getId());
            menuMap.put("inStock", inStock);
            return menuMap;
        }).collect(Collectors.toList());
    }

    @PostMapping("/UploadTemp")
    @ResponseBody
    public Map<String, Object> uploadTemp(@RequestParam("ProfilePicture") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();

        // Check empty file
        if (file == null || file.isEmpty()) {
            return errorResponse("No file selected!");
        }

        // Check file size
        if (file.getSize() > MAX_FILE_SIZE) {
            return errorResponse("File too large! Max size is 5MB.");
        }

        // Validate real image
        if (!isRealImage(file)) {
            return errorResponse("Uploaded file is not a valid image!");
        }

        // Return success JSON
        response.put("status", "success");
        response.put("message", "File is valid!");
        return response;
    }
    
    private Map<String, Object> errorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "error");
        response.put("message", message);
        return response;
    }
    
    // Helper method to validate image
    private boolean isRealImage(MultipartFile file) {
        try {
            try (TikaInputStream tis = TikaInputStream.get(file.getInputStream())) {
                AutoDetectParser parser = new AutoDetectParser();
                Metadata metadata = new Metadata();
                parser.parse(tis, new BodyContentHandler(), metadata, new ParseContext());
                String mimeType = metadata.get("Content-Type");
                if (mimeType == null || !mimeType.startsWith("image/")) {
                    return false;
                }
            }

            BufferedImage img = ImageIO.read(file.getInputStream());
            if (img == null) return false;

            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    @GetMapping("/findmenu")
    public String findallmenu(MenuBean obj, Model m) {
        List<MenuBean> lst = menuRepo.findAllMenus();
        return "";
    }
}