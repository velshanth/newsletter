    package org.guvi.dto;

    import jakarta.validation.constraints.Future;
    import jakarta.validation.constraints.NotBlank;
    import jakarta.validation.constraints.NotNull;

    import java.time.Instant;
    import java.time.LocalDateTime;
    import java.time.OffsetDateTime;

    public class ScheduleCampaignRequest {
        @NotBlank(message = "Campaign ID must not be blank")
        private String id;

        @NotNull(message = "Scheduled time must not be null")
        @Future(message = "Scheduled time must be in the future")
        private Instant scheduledTime;
        public ScheduleCampaignRequest() {
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public Instant getScheduledTime() {
            return scheduledTime;
        }

        public void setScheduledTime(Instant scheduledTime) {
            this.scheduledTime = scheduledTime;
        }
    }
