package com.example.spoonful;

public class Subjects {
    private String name, description,enseignant,code,id;

    public Subjects(String name, String description, String enseignant, String code,String id) {
        this.name = name;
        this.description = description;
        this.enseignant = enseignant;
        this.code = code;
        this.id = id;

    }

    public String getName() {
        return name;
    }
    public String getId() {
        return id;
    }
public void setId(String id) {
        this.id = id;
}
    public String getDescription() {
        return description;
    }

    public String getEnseignant() {
        return enseignant;
    }

    public String getCode() {
        return code;
    }
    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setEnseignant(String enseignant) {
        this.enseignant = enseignant;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
