package com.example.bankcards.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Entity
@Table(name="roles")
@Data
@RequiredArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class Roles extends BaseEntity{

    @Column(name="name")
    private String name;


    @ManyToMany(mappedBy="roles", fetch= FetchType.LAZY)
    private List<User> users;

    public Roles(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "Role{" +
               "id: " + super.getId() + ", " +
               "name: " + name + "}";
    }

}