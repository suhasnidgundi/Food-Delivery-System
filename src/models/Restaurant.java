package models;

import java.time.LocalDateTime;

public class Restaurant {
    private int id;
    private String name;
    private String description;
    private String address;
    private String phone;
    private String email;
    private int managerId;
    private boolean isActive;
    private LocalDateTime createdAt;

    public Restaurant() {}

    public Restaurant(String name, String address, String phone, int managerId) {
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.managerId = managerId;
        this.isActive = true;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public int getManagerId() { return managerId; }
    public void setManagerId(int managerId) { this.managerId = managerId; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return name;
    }
}
