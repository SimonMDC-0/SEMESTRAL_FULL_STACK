package com.thy.backend.model;

import jakarta.persistence.*;

/**
 * Entidad JPA que representa una diapositiva del carrusel principal (Hero) en la tabla "carousel_slides".
 */
@Entity
@Table(name = "carousel_slides")
public class CarouselSlide {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Titulo principal mostrado en la diapositiva
    @Column(nullable = false)
    private String title;

    // Texto descriptivo de la diapositiva
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    // Texto del boton de llamada a la accion
    @Column(nullable = false)
    private String buttonText;

    // Ruta o URL de la imagen de la diapositiva
    @Column(nullable = false, columnDefinition = "TEXT")
    private String image;

    // Texto alternativo de accesibilidad para la imagen
    @Column(nullable = false)
    private String imageAlt;

    public CarouselSlide() {}

    public CarouselSlide(String title, String description, String buttonText, String image, String imageAlt) {
        this.title = title;
        this.description = description;
        this.buttonText = buttonText;
        this.image = image;
        this.imageAlt = imageAlt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getButtonText() { return buttonText; }
    public void setButtonText(String buttonText) { this.buttonText = buttonText; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public String getImageAlt() { return imageAlt; }
    public void setImageAlt(String imageAlt) { this.imageAlt = imageAlt; }
}
