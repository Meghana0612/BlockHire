package com.blockhire.backend.dto;

import com.blockhire.backend.entity.User;
import com.blockhire.backend.entity.enums.Role;

public class AuthResponse {

    private Long userId;
    private String fullName;
    private String email;
    private Role role;
    private String walletAddress;

    /**
     * Student.id (when role=STUDENT) or Company.id (when role=COMPANY,
     * wired up in Phase 5). Null for ADMIN. Lets the desktop client
     * immediately call GET /api/students/{profileId} after login.
     */
    private Long profileId;

    public AuthResponse() {
    }

    public AuthResponse(User user) {
        this.userId = user.getId();
        this.fullName = user.getFullName();
        this.email = user.getEmail();
        this.role = user.getRole();
        this.walletAddress = user.getWalletAddress();
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getWalletAddress() {
        return walletAddress;
    }

    public void setWalletAddress(String walletAddress) {
        this.walletAddress = walletAddress;
    }

    public Long getProfileId() {
        return profileId;
    }

    public void setProfileId(Long profileId) {
        this.profileId = profileId;
    }
}