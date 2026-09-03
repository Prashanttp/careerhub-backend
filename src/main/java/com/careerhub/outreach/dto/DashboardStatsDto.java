package com.careerhub.outreach.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDto {

    private long totalLeads;
    private long totalSent;
    private long totalQueued;
    private long sentToday;
    private int dailyLimit;
    private boolean gmailConnected;
}
