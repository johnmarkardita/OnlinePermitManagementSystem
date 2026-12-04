package com.example.onlinepermitmanagementsystem;

public class Inspector {
    private final String name;
    private final String role;
    private final String feeOrRate;
    private final int avatarResId;
    private final boolean verifiedBadge;

    public Inspector(String name, String role, String feeOrRate, int avatarResId, boolean verifiedBadge) {
        this.name = name;
        this.role = role;
        this.feeOrRate = feeOrRate;
        this.avatarResId = avatarResId;
        this.verifiedBadge = verifiedBadge;
    }

    public String getName() {
        return name;
    }

    public String getRole() {
        return role;
    }

    public String getFeeOrRate() {
        return feeOrRate;
    }

    public int getAvatarResId() {
        return avatarResId;
    }

    public boolean hasVerifiedBadge() {
        return verifiedBadge;
    }
}