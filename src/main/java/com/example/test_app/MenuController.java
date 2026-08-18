package com.example.test_app;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/menus")
public class MenuController {

    private final MenuRepository menuRepository;
    private final IngredientRepository ingredientRepository;
    private final WeeklyPlanRepository weeklyRepository; // ★追加：献立側も確認できるようにする

    public MenuController(MenuRepository menuRepository, IngredientRepository ingredientRepository, WeeklyPlanRepository weeklyRepository) {
        this.menuRepository = menuRepository;
        this.ingredientRepository = ingredientRepository;
        this.weeklyRepository = weeklyRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("menus", menuRepository.findAll());
        model.addAttribute("ingredients", ingredientRepository.findAll());
        return "menus";
    }

    @PostMapping
    public String createMenu(@RequestParam String name, @RequestParam(required = false) String instructions) {
        Menu menu = new Menu(name);
        menu.setInstructions(instructions);
        menuRepository.save(menu);
        return "redirect:/menus";
    }

    @PostMapping("/import-recipe")
    public String importRecipe(@RequestParam("recipeData") String recipeData) {
        if (recipeData == null || recipeData.trim().isEmpty()) return "redirect:/menus";

        String[] lines = recipeData.split("\\r?\\n");
        Menu currentMenu = null;
        StringBuilder currentInstructions = new StringBuilder();

        for (String line : lines) {
            String trimmedLine = line.trim();
            if (trimmedLine.isEmpty()) continue;

            if (trimmedLine.startsWith("レシピ名,") || trimmedLine.startsWith("レシピ名\t")) {
                if (currentMenu != null) {
                    currentMenu.setInstructions(currentInstructions.toString().trim());
                    menuRepository.save(currentMenu);
                    currentInstructions.setLength(0);
                }

                String[] parts = trimmedLine.split("[,\\t]", 2);
                if (parts.length >= 2) {
                    currentMenu = new Menu(parts[1].trim());
                    menuRepository.save(currentMenu);
                }
            }
            else if (trimmedLine.startsWith("作り方,") || trimmedLine.startsWith("作り方\t")) {
                String[] parts = trimmedLine.split("[,\\t]", 2);
                if (parts.length >= 2 && !parts[1].trim().isEmpty()) {
                    if (currentInstructions.length() > 0) currentInstructions.append("\n");
                    currentInstructions.append(parts[1].trim());
                }
            }
            else if (currentMenu != null) {
                String[] parts = trimmedLine.split("[,\\t]");
                boolean isIngredientLine = false;
                if (parts.length >= 2) {
                    try {
                        Double.parseDouble(parts[1].trim());
                        isIngredientLine = true;
                    } catch (NumberFormatException e) {
                        isIngredientLine = false;
                    }
                }

                if (isIngredientLine) {
                    String ingredientName = parts[0].trim();
                    Double amount = Double.parseDouble(parts[1].trim());
                    String unit = (parts.length >= 3 && !parts[2].trim().isEmpty()) ? parts[2].trim() : "個";

                    Ingredient ingredient = ingredientRepository.findByName(ingredientName)
                            .orElseGet(() -> {
                                Ingredient newIng = new Ingredient(ingredientName, 1.0, unit, 0);
                                return ingredientRepository.save(newIng);
                            });

                    currentMenu.getDetails().add(new MenuDetail(ingredient, amount, unit));
                } else {
                    if (currentInstructions.length() > 0) currentInstructions.append("\n");
                    currentInstructions.append(trimmedLine);
                }
            }
        }

        if (currentMenu != null) {
            currentMenu.setInstructions(currentInstructions.toString().trim());
            menuRepository.save(currentMenu);
        }

        return "redirect:/menus";
    }

    // ★安全な個別メニュー削除
    @PostMapping("/{id}/delete")
    public String deleteMenu(@PathVariable Long id) {
        cleanAndRemoveMenu(id);
        return "redirect:/menus";
    }

    // ★安全な複数メニュー一括削除
    @PostMapping("/bulk-delete")
    public String bulkDeleteMenus(@RequestParam(value = "ids", required = false) List<Long> ids) {
        if (ids != null && !ids.isEmpty()) {
            for (Long id : ids) {
                cleanAndRemoveMenu(id);
            }
        }
        return "redirect:/menus";
    }

    // 献立プラン（WeeklyPlan）でお掃除してから削除する共通メソッド
    private void cleanAndRemoveMenu(Long menuId) {
        // 1週間献立の登録をチェックして、消すメニューがあれば null（未定）にする
        Optional<WeeklyPlan> planOpt = weeklyRepository.findById(1L);
        if (planOpt.isPresent()) {
            WeeklyPlan plan = planOpt.get();
            boolean updated = false;
            if (plan.getDay1() != null && plan.getDay1().getId().equals(menuId)) { plan.setDay1(null); updated = true; }
            if (plan.getDay2() != null && plan.getDay2().getId().equals(menuId)) { plan.setDay2(null); updated = true; }
            if (plan.getDay3() != null && plan.getDay3().getId().equals(menuId)) { plan.setDay3(null); updated = true; }
            if (plan.getDay4() != null && plan.getDay4().getId().equals(menuId)) { plan.setDay4(null); updated = true; }
            if (plan.getDay5() != null && plan.getDay5().getId().equals(menuId)) { plan.setDay5(null); updated = true; }
            if (plan.getDay6() != null && plan.getDay6().getId().equals(menuId)) { plan.setDay6(null); updated = true; }
            if (plan.getDay7() != null && plan.getDay7().getId().equals(menuId)) { plan.setDay7(null); updated = true; }

            if (updated) {
                weeklyRepository.save(plan);
            }
        }
        // お掃除が終わったので安全にメニュー本体を削除
        menuRepository.deleteById(menuId);
    }

    @PostMapping("/{id}/add-ingredient")
    public String addIngredient(@PathVariable Long id, @RequestParam Long ingredientId, @RequestParam Double amount) {
        Menu menu = menuRepository.findById(id).orElseThrow();
        Ingredient ingredient = ingredientRepository.findById(ingredientId).orElseThrow();
        menu.getDetails().add(new MenuDetail(ingredient, amount, ingredient.getUnit()));
        menuRepository.save(menu);
        return "redirect:/menus";
    }

    @PostMapping("/{menuId}/details/{detailId}/delete")
    public String deleteIngredientFromMenu(@PathVariable Long menuId, @PathVariable Long detailId) {
        Menu menu = menuRepository.findById(menuId).orElseThrow();
        menu.getDetails().removeIf(detail -> detail.getId().equals(detailId));
        menuRepository.save(menu);
        return "redirect:/menus";
    }
}