package com.habits.core;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.List;

public class Habit {
    private String name;
    
    @JsonProperty("created_at")
    private String createdAt;
    
    private List<String> completions = new ArrayList<>();

    public Habit() {}

    public Habit(String name, String createdAt, List<String> completions) {
        this.name = name;
        this.createdAt = createdAt;
        this.completions = completions != null ? completions : new ArrayList<>();
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public List<String> getCompletions() { return completions; }
    public void setCompletions(List<String> completions) { this.completions = completions; }
}