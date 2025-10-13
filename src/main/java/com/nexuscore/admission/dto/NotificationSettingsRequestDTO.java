package com.nexuscore.admission.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationSettingsRequestDTO {
    private boolean notifyOnNewApplication;
    private boolean notifyOnDocumentUpload;
    private boolean notifyOnStatusChange;
}
