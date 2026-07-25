package com.example.suco.model;

import jakarta.persistence.*;

@Entity
public class LoaiSuCo {
    @Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;

    private String ten;
    private String iconUrl;   // icon của loại sự cố

    @Column(name = "icon_public_id")
    private String iconPublicId;

    public LoaiSuCo() {}
    // getters và setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTen() { return ten; }
    public void setTen(String ten) { this.ten = ten; }

    public String getIconUrl() { return iconUrl; }
    public void setIconUrl(String iconUrl) { this.iconUrl = iconUrl; }

    public String getIconPublicId() { return iconPublicId; }
    public void setIconPublicId(String iconPublicId) { this.iconPublicId = iconPublicId; }
}
