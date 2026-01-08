package com.SpringBoost.cafe_house.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.SpringBoost.cafe_house.Model.CategoryBean;
import com.SpringBoost.cafe_house.Model.MenuBean;
import com.SpringBoost.cafe_house.Model.TableBean;
import com.SpringBoost.cafe_house.Model.TableStatus;
import com.SpringBoost.cafe_house.Model.UserBean;
import com.SpringBoost.cafe_house.Repository.CategoryRepository;
import com.SpringBoost.cafe_house.Repository.IngredientRepository;
import com.SpringBoost.cafe_house.Repository.MenuRepo;
import com.SpringBoost.cafe_house.Repository.TableRepository;
import com.SpringBoost.cafe_house.Repository.UserRepository;
import com.SpringBoost.cafe_house.Service.CategoryService;
import com.SpringBoost.cafe_house.Service.CategoryServiceImpl;

@Controller
@RequestMapping("/tables")
public class TableController {

    @Autowired
    private TableRepository tableRepo;
   
    @GetMapping("/list")
    public String listTables(Model m) {
    	List<TableBean> activeTables = tableRepo.findAll();
        List<TableBean> deletedTables = tableRepo.findDeleted();

        m.addAttribute("tables", activeTables);
        m.addAttribute("deletedTables", deletedTables);
        return "table_list"; 
    }
    @GetMapping("/add")
    public String showAddForm(Model m) {
        m.addAttribute("table", new TableBean());
        m.addAttribute("statuses", TableStatus.values());
        m.addAttribute("formAction", "/tables/save");
        return "table_form";
    }
 @PostMapping("/save")
    public String saveTable(@ModelAttribute TableBean table,Model m) {
	 if (tableRepo.existsByName(table.getName())) {
	        m.addAttribute("error", "Table number already exists!");
	        m.addAttribute("table", table);
	        m.addAttribute("statuses", TableStatus.values());
	        m.addAttribute("formAction", "/tables/save");
	        return "table_form";}
	 
        if (table.getStatus() == null) {
            table.setStatus(TableStatus.AVAILABLE);
        }
        table.setIsdelete(false); 
        tableRepo.insertTable(table);
        return "redirect:/tables/list";
    }
 @GetMapping("/edit/{id}")
 public String showEditForm(@PathVariable int id, Model m) {
     TableBean table = tableRepo.findById(id);
     m.addAttribute("table", table);
     m.addAttribute("statuses", TableStatus.values());
     m.addAttribute("formAction", "/tables/update");
     return "table_form";
 }
 
 @PostMapping("/update")
 public String updateTable(@ModelAttribute TableBean table) {
     if (table.getStatus() == null) {
         table.setStatus(TableStatus.AVAILABLE);
     }
     tableRepo.editTable(table);
     return "redirect:/tables/list";
 }
 @GetMapping("/delete/{id}")
 public String deleteTable(@PathVariable int id) {
     tableRepo.deleteTable(id);
     return "redirect:/tables/list";
 }
 @PostMapping("/recall/{id}")
 public String recallTable(@PathVariable int id) {
     tableRepo.recallTable(id);
     return "redirect:/tables/list";
 }
 @GetMapping("/check-name")
 @ResponseBody
 public boolean checkTableName(@RequestParam String name) {
     return tableRepo.existsByName(name);
 }

}
