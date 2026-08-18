package com.example.test_app;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/ingredients")
public class IngredientController {

    private final IngredientRepository repository;
    private final MenuRepository menuRepository;

    public IngredientController(IngredientRepository repository, MenuRepository menuRepository) {
        this.repository = repository;
        this.menuRepository = menuRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("ingredients", repository.findAll());
        model.addAttribute("newIngredient", new Ingredient());
        return "ingredients";
    }

    @PostMapping
    public String save(Ingredient ingredient) {
        Optional<Ingredient> existing = repository.findByName(ingredient.getName());
        if (existing.isPresent()) {
            Ingredient target = existing.get();
            target.setBaseQuantity(ingredient.getBaseQuantity());
            target.setUnit(ingredient.getUnit());
            target.setPrice(ingredient.getPrice());
            if (ingredient.getCurrentStock() != null) {
                target.setCurrentStock(ingredient.getCurrentStock());
            }
            repository.save(target);
        } else {
            if (ingredient.getCurrentStock() == null) ingredient.setCurrentStock(0.0);
            repository.save(ingredient);
        }
        return "redirect:/ingredients";
    }

    @PostMapping("/bulk-import")
    public String bulkImport(@RequestParam("csvData") String csvData) {
        if (csvData != null && !csvData.trim().isEmpty()) {
            String[] lines = csvData.split("\\r?\\n");
            for (String line : lines) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split("[,\\t]");
                if (parts.length >= 4) {
                    try {
                        String name = parts[0].trim();
                        Double baseQuantity = Double.parseDouble(parts[1].trim());
                        String unit = parts[2].trim();
                        Integer price = Integer.parseInt(parts[3].trim().replaceAll("[^0-9]", ""));

                        Optional<Ingredient> existing = repository.findByName(name);
                        if (existing.isPresent()) {
                            Ingredient ing = existing.get();
                            ing.setBaseQuantity(baseQuantity);
                            ing.setUnit(unit);
                            ing.setPrice(price);
                            repository.save(ing);
                        } else {
                            repository.save(new Ingredient(name, baseQuantity, unit, price));
                        }
                    } catch (Exception e) {}
                }
            }
        }
        return "redirect:/ingredients";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        deleteSingleIngredient(id);
        return "redirect:/ingredients";
    }

    @PostMapping("/bulk-delete")
    public String bulkDelete(@RequestParam(value = "ids", required = false) List<Long> ids) {
        if (ids != null && !ids.isEmpty()) {
            for (Long id : ids) {
                deleteSingleIngredient(id);
            }
        }
        return "redirect:/ingredients";
    }

    private void deleteSingleIngredient(Long id) {
        Optional<Ingredient> ingOpt = repository.findById(id);
        if (ingOpt.isPresent()) {
            Ingredient targetIng = ingOpt.get();
            List<Menu> menus = menuRepository.findAll();
            for (Menu menu : menus) {
                boolean removed = menu.getDetails().removeIf(detail -> detail.getIngredient() != null && detail.getIngredient().getId().equals(id));
                if (removed) menuRepository.save(menu);
            }
            repository.delete(targetIng);
        }
    }
}