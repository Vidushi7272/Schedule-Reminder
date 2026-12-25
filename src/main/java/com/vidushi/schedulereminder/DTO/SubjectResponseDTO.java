
package com.vidushi.schedulereminder.DTO;

public class SubjectResponseDTO {

    private Long id;
    private String title;
    private String color;

    public SubjectResponseDTO(Long id, String title, String color) {
        this.id = id;
        this.title = title;
        this.color = color;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getColor() {
        return color;
    }
}
