package com.example.test_app;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class WeeklyPlan {

    @Id
    private Long id = 1L; // 常にID=1のデータ（1週間分）だけを使い回します

    @ManyToOne private Menu day1;
    @ManyToOne private Menu day2;
    @ManyToOne private Menu day3;
    @ManyToOne private Menu day4;
    @ManyToOne private Menu day5;
    @ManyToOne private Menu day6;
    @ManyToOne private Menu day7;

    public WeeklyPlan() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Menu getDay1() { return day1; } public void setDay1(Menu day1) { this.day1 = day1; }
    public Menu getDay2() { return day2; } public void setDay2(Menu day2) { this.day2 = day2; }
    public Menu getDay3() { return day3; } public void setDay3(Menu day3) { this.day3 = day3; }
    public Menu getDay4() { return day4; } public void setDay4(Menu day4) { this.day4 = day4; }
    public Menu getDay5() { return day5; } public void setDay5(Menu day5) { this.day5 = day5; }
    public Menu getDay6() { return day6; } public void setDay6(Menu day6) { this.day6 = day6; }
    public Menu getDay7() { return day7; } public void setDay7(Menu day7) { this.day7 = day7; }
}