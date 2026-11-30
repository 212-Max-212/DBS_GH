package com.example.products;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductDao productDao;

    public ProductController(ProductDao productDao) {
        this.productDao = productDao;
    }

    @GetMapping
    public String getAll(
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(defaultValue = "asc") String direction,
            Model model
    ) {
        List<Product> products = productDao.findAll();

        Comparator<Product> comparator = switch (sort) {
            case "price" -> Comparator.comparing(Product::price);
            case "stock" -> Comparator.comparingInt(Product::stock);
            default -> Comparator.comparing(Product::name, String.CASE_INSENSITIVE_ORDER);
        };

        if (direction.equals("desc")) comparator = comparator.reversed();

        products = products
                .stream()
                .sorted(comparator)
                .toList();

        model.addAttribute("products", products);
        model.addAttribute("sort", sort);
        model.addAttribute("direction", direction);

        model.addAttribute("nameDirection", sort.equals("name") && direction.equals("asc") ? "desc" : "asc");
        model.addAttribute("priceDirection", sort.equals("price") && direction.equals("asc") ? "desc" : "asc");
        model.addAttribute("stockDirection", sort.equals("stock") && direction.equals("asc") ? "desc" : "asc");

        return "products";
    }

    @PostMapping
    public String create(
            @Valid @ModelAttribute("product") Product product,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (result.hasErrors()) {
            model.addAttribute("isEdit", false);
            model.addAttribute("productId", null);
            return "product-form";
        }

        productDao.create(new Product(null, product.name(), product.price(), product.stock()));
        redirectAttributes.addFlashAttribute("success", "Product created successfully!");

        return "redirect:/products";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("product", emptyProduct());
        model.addAttribute("isEdit", false);
        model.addAttribute("productId", null);

        return "product-form";
    }


    @PostMapping("/edit/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("product") Product product,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (result.hasErrors()) {
            model.addAttribute("isEdit", true);
            model.addAttribute("productId", id);
            return "product-form";
        }

        productDao.update(new Product(id, product.name(), product.price(), product.stock()));
        redirectAttributes.addFlashAttribute("success", "Product updated successfully!");

        return "redirect:/products";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("product", productDao.findById(id));
        model.addAttribute("isEdit", true);
        model.addAttribute("productId", id);

        return "product-form";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productDao.delete(id);
        redirectAttributes.addFlashAttribute("success", "Product deleted successfully!");

        return "redirect:/products";
    }

    private Product emptyProduct() {
        return new Product(null, "", BigDecimal.ZERO, 0);
    }
}
