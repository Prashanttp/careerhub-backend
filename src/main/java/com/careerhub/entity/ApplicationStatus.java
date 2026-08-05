package com.careerhub.entity;

public enum ApplicationStatus {
    APPLIED,
    INTERVIEWING,
    OFFERED,
    REJECTED,
    ACCEPTED;

    public boolean canTransitionTo(ApplicationStatus nextStatus) {
        if (this == nextStatus) return true;
        if (nextStatus == REJECTED) return true; // Can always be rejected
        switch (this) {
            case APPLIED:
                return nextStatus == INTERVIEWING || nextStatus == OFFERED;
            case INTERVIEWING:
                return nextStatus == OFFERED;
            case OFFERED:
                return nextStatus == ACCEPTED;
            case ACCEPTED:
            case REJECTED:
                return false; // Terminal states
            default:
                return false;
        }
    }
}
