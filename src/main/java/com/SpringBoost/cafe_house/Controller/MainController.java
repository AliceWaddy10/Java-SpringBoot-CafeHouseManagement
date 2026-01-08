package com.SpringBoost.cafe_house.Controller;

import java.util.Date;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import com.SpringBoost.cafe_house.Model.RoleBean;
import com.SpringBoost.cafe_house.Model.UserBean;
import com.SpringBoost.cafe_house.Repository.CategoryRepository;
import com.SpringBoost.cafe_house.Repository.IngredientRepository;
import com.SpringBoost.cafe_house.Repository.MenuRepo;
import com.SpringBoost.cafe_house.Repository.PaymentRepository;
import com.SpringBoost.cafe_house.Repository.RoleRepository;
import com.SpringBoost.cafe_house.Repository.TableRepository;
import com.SpringBoost.cafe_house.Repository.UserRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class MainController {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private RoleRepository roleRepository;

	@Autowired
	private CategoryRepository categoryRepo;

	@Autowired
	private MenuRepo menuRepo;

	@Autowired
	private TableRepository tableRepo;

	@Autowired
	private IngredientRepository ingredientRepository;

	@Autowired
	private PaymentRepository paymentRepository;

	// --- LOGIN PAGE ---
	@GetMapping({ "/", "/login" })
	public String loginPage(@RequestParam(required = false) String resetSuccess,
			@RequestParam(required = false) String email, Model model) {
		UserBean login = new UserBean();

		// Pre-fill email if provided in URL parameter
		if (email != null && !email.trim().isEmpty()) {
			login.setEmail(email);
		}

		model.addAttribute("login", login);
		if ("true".equals(resetSuccess)) {
			model.addAttribute("successMsg", "Password reset successfully! You can now login with your new password.");
		}
		return "login";
	}

	// --- REGISTER PAGE ---
	@GetMapping("/register")
	public String registerPage(Model model, @RequestHeader(value = "Referer", required = false) String referer) {
		if (referer == null || !referer.contains("/login")) {
			return "redirect:/login";
		}
		model.addAttribute("user", new UserBean());
		return "register";
	}

	// --- REGISTER USER ---
	@PostMapping("/register")
	public String registerUser(@ModelAttribute("user") UserBean user, BindingResult result, Model model) {

		// Set default role BEFORE validation
		user.setRole(2);

		// Validate manually now
		if (result.hasErrors()) {
			return "register";
		}

		if (userRepository.findByEmail(user.getEmail()) != null) {
			model.addAttribute("errorMsg", "Email already registered!");
			return "register";
		}

		user.setCreatedAt(new Date());
		user.setIsDelete(0);
		userRepository.save(user);

		model.addAttribute("successMsg", "User registered successfully!");
		return "redirect:/login";
	}

	// --- LOGIN USER ---
	@PostMapping("/login")
	public String loginUser(@ModelAttribute("login") UserBean login, BindingResult result, Model model,
			HttpSession session) {

		// Add login object to model for error cases
		model.addAttribute("login", login);

		UserBean user = userRepository.login(login.getEmail(), login.getPassword());

		if (user == null) {
			model.addAttribute("errorMsg", "Invalid email or password!");
			return "login";
		}

		RoleBean role = roleRepository.getRoleById(user.getRole());
		if (role == null) {
			model.addAttribute("errorMsg", "User role not found!");
			return "login";
		}

		// Save session info
		session.setAttribute("loggedUser", user);
		session.setAttribute("role", role.getName());

		// Redirect to dashboard based on role ID
		if (user.getRole() == 1) { // Super Admin
			return "redirect:/super-admin/dashboard";
		} else if (user.getRole() == 3) { // Admin
			return "redirect:/admin/dashboard";
		} else if (user.getRole() == 2) { // Cashier
			return "redirect:/cashierdashboard";
		} else {
			model.addAttribute("errorMsg", "Unknown role!");
			return "login";
		}
	}

	// --- SUPER ADMIN DASHBOARD ---
	@GetMapping("/super-admin/dashboard")
	public String superAdminDashboard(HttpSession session, Model model) {
		UserBean loggedUser = (UserBean) session.getAttribute("loggedUser");
		if (loggedUser == null) {
			return "redirect:/login";
		}

		// Verify user is actually Super Admin
		if (loggedUser.getRole() != 1) {
			return "redirect:/access-denied";
		}

		model.addAttribute("username", loggedUser.getName());
		model.addAttribute("totalUsers", userRepository.countAllUsers()); // All users including super admins
		model.addAttribute("outOfStock", ingredientRepository.countOutOfStock());
		Double todayRevenue = paymentRepository.getTotalForToday();
		model.addAttribute("todayRevenue", todayRevenue);

		return "super-admindashboard"; // Your actual template name
	}

	// --- ADMIN DASHBOARD ---
	@GetMapping("/admindashboard")
	public String adminDashboard(HttpSession session, Model model) {
		UserBean loggedUser = (UserBean) session.getAttribute("loggedUser");
		if (loggedUser == null) {
			return "redirect:/login";
		}

		// Verify user is Admin (role 3)
		if (loggedUser.getRole() != 3) {
			return "redirect:/access-denied";
		}

		model.addAttribute("username", loggedUser.getName());
		model.addAttribute("totalUsers", userRepository.countNonSuperAdminUsers()); // Only non-super-admin users
		model.addAttribute("outOfStock", ingredientRepository.countOutOfStock());
		Double todayRevenue = paymentRepository.getTotalForToday();
		model.addAttribute("todayRevenue", todayRevenue);

		return "admindashboard"; // Your actual template name
	}

	// --- CASHIER DASHBOARD ---
	@GetMapping("/cashierdashboard")
	public String cashierDashboard(HttpSession session, Model model) {
		UserBean loggedUser = (UserBean) session.getAttribute("loggedUser");
		if (loggedUser == null) {
			return "redirect:/login";
		}

		model.addAttribute("username", loggedUser.getName());
		model.addAttribute("tables", tableRepo.findAll());
		model.addAttribute("categories", categoryRepo.getAllCategories());
		model.addAttribute("menuItems", menuRepo.getAllMenus());
		return "cashierdashboard"; // Your actual template name
	}

	// --- LOGOUT ---
	@GetMapping("/logout")
	public String logout(HttpSession session) {
		session.invalidate();
		return "redirect:/login";
	}
}