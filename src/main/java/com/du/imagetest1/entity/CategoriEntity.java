package com.du.imagetest1.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@Table(name="Categori")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CategoriEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Long categoryId;

    @Column(name = "category_name")
    private String categoryName;

    @Column(name = "major_category")
    private String majorCategory;

    @Column(name = "medium_category")
    private String mediumCategory;

    @Column(name = "minor_category")
    private String minorCategory;

    @Column(name = "category_url")
    private String categoryUrl;
}
