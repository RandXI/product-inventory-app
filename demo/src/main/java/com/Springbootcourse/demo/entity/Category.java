package com.Springbootcourse.demo.entity;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "categories")
public class Category {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @NotBlank
    @Column (name = "name", nullable = false, unique = true)
   private String name;
   @OneToMany(mappedBy = "category")
private List<Product> products = new ArrayList<>();

    public List<Product> getProducts() {
    return products;
}

   public void setProducts(List<Product> products) {
    this.products = products;
   }

    public Category() {
    }   
}
