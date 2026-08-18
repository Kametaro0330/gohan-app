package com.example.test_app;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/weekly")
public class WeeklyController {

    private final WeeklyPlanRepository weeklyRepository;
    private final MenuRepository menuRepository;
    private final IngredientRepository ingredientRepository;

    public WeeklyController(WeeklyPlanRepository weeklyRepository, MenuRepository menuRepository, IngredientRepository ingredientRepository) {
        this.weeklyRepository = weeklyRepository;
        this.menuRepository = menuRepository;
        this.ingredientRepository = ingredientRepository;
    }

    @GetMapping
    public String showWeeklyPlan(Model model) {
        WeeklyPlan plan = weeklyRepository.findById(1L).orElse(new WeeklyPlan());
        model.addAttribute("plan", plan);
        model.addAttribute("menus", menuRepository.findAll());

        int totalCost = 0;
        Map<String, Double> shoppingList = new LinkedHashMap<>();
        Map<String, String> unitMap = new HashMap<>();

        Menu[] days = {plan.getDay1(), plan.getDay2(), plan.getDay3(), plan.getDay4(), plan.getDay5(), plan.getDay6(), plan.getDay7()};

        for (Menu menu : days) {
            if (menu != null) {
                totalCost += menu.getTotalPrice();
                for (MenuDetail detail : menu.getDetails()) {
                    String ingName = detail.getIngredient().getName();
                    shoppingList.put(ingName, shoppingList.getOrDefault(ingName, 0.0) + detail.getAmount());
                    unitMap.put(ingName, detail.getUnit());
                }
            }
        }

        model.addAttribute("totalCost", totalCost);
        model.addAttribute("shoppingList", shoppingList);
        model.addAttribute("unitMap", unitMap);

        return "weekly";
    }

    @PostMapping("/update")
    public String updatePlan(@RequestParam(required = false) Long day1Id, @RequestParam(required = false) Long day2Id,
                             @RequestParam(required = false) Long day3Id, @RequestParam(required = false) Long day4Id,
                             @RequestParam(required = false) Long day5Id, @RequestParam(required = false) Long day6Id,
                             @RequestParam(required = false) Long day7Id) {
        WeeklyPlan plan = weeklyRepository.findById(1L).orElse(new WeeklyPlan());
        plan.setDay1(day1Id != null ? menuRepository.findById(day1Id).orElse(null) : null);
        plan.setDay2(day2Id != null ? menuRepository.findById(day2Id).orElse(null) : null);
        plan.setDay3(day3Id != null ? menuRepository.findById(day3Id).orElse(null) : null);
        plan.setDay4(day4Id != null ? menuRepository.findById(day4Id).orElse(null) : null);
        plan.setDay5(day5Id != null ? menuRepository.findById(day5Id).orElse(null) : null);
        plan.setDay6(day6Id != null ? menuRepository.findById(day6Id).orElse(null) : null);
        plan.setDay7(day7Id != null ? menuRepository.findById(day7Id).orElse(null) : null);
        weeklyRepository.save(plan);
        return "redirect:/weekly";
    }

    @PostMapping("/generate")
    public String generateRandomPlan(@RequestParam("budget") int budget) {
        WeeklyPlan plan = weeklyRepository.findById(1L).orElse(new WeeklyPlan());
        List<Menu> allMenus = menuRepository.findAll();
        if (allMenus.isEmpty()) return "redirect:/weekly";

        Menu[] newDays = new Menu[7];
        int currentTotal = 0;
        Random random = new Random();

        for (int i = 0; i < 7; i++) {
            int remainingBudget = budget - currentTotal;
            List<Menu> affordableMenus = allMenus.stream()
                    .filter(m -> m.getTotalPrice() <= remainingBudget).collect(Collectors.toList());
            if (affordableMenus.isEmpty()) break;
            Menu selected = affordableMenus.get(random.nextInt(affordableMenus.size()));
            newDays[i] = selected;
            currentTotal += selected.getTotalPrice();
        }

        plan.setDay1(newDays[0]); plan.setDay2(newDays[1]); plan.setDay3(newDays[2]); plan.setDay4(newDays[3]);
        plan.setDay5(newDays[4]); plan.setDay6(newDays[5]); plan.setDay7(newDays[6]);
        weeklyRepository.save(plan);
        return "redirect:/weekly";
    }

    @PostMapping("/clear")
    public String clearPlan() {
        weeklyRepository.deleteById(1L);
        return "redirect:/weekly";
    }

    // ★買い物リストのものを冷蔵庫（在庫）に一括追加
    @PostMapping("/buy-all")
    public String buyAll() {
        WeeklyPlan plan = weeklyRepository.findById(1L).orElse(new WeeklyPlan());
        Map<String, Double> shoppingList = new LinkedHashMap<>();
        Menu[] days = {plan.getDay1(), plan.getDay2(), plan.getDay3(), plan.getDay4(), plan.getDay5(), plan.getDay6(), plan.getDay7()};

        for (Menu menu : days) {
            if (menu != null) {
                for (MenuDetail detail : menu.getDetails()) {
                    String ingName = detail.getIngredient().getName();
                    shoppingList.put(ingName, shoppingList.getOrDefault(ingName, 0.0) + detail.getAmount());
                }
            }
        }

        for (Map.Entry<String, Double> entry : shoppingList.entrySet()) {
            ingredientRepository.findByName(entry.getKey()).ifPresent(ing -> {
                double current = ing.getCurrentStock() != null ? ing.getCurrentStock() : 0.0;
                ing.setCurrentStock(current + entry.getValue());
                ingredientRepository.save(ing);
            });
        }
        return "redirect:/weekly";
    }

    // ★「作ったよ！」で在庫を消費
    @PostMapping("/cook/{day}")
    public String cookMenu(@PathVariable int day) {
        WeeklyPlan plan = weeklyRepository.findById(1L).orElse(new WeeklyPlan());
        Menu menuToCook = null;
        switch (day) {
            case 1: menuToCook = plan.getDay1(); break;
            case 2: menuToCook = plan.getDay2(); break;
            case 3: menuToCook = plan.getDay3(); break;
            case 4: menuToCook = plan.getDay4(); break;
            case 5: menuToCook = plan.getDay5(); break;
            case 6: menuToCook = plan.getDay6(); break;
            case 7: menuToCook = plan.getDay7(); break;
        }

        if (menuToCook != null) {
            for (MenuDetail detail : menuToCook.getDetails()) {
                Ingredient ing = detail.getIngredient();
                if (ing != null) {
                    double current = ing.getCurrentStock() != null ? ing.getCurrentStock() : 0.0;
                    // 消費してマイナスになってもOK（次回買う目安になります）
                    ing.setCurrentStock(current - detail.getAmount());
                    ingredientRepository.save(ing);
                }
            }
        }
        return "redirect:/weekly";
    }
}