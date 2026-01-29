package com.antigravity.machineevents.model;

import jakarta.persistence.*;
import org.hibernate.annotations.DynamicUpdate;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "machine_events", indexes = {
        @Index(name = "idx_machine_time", columnList = "machineId, eventTime"),
        @Index(name = "idx_event_time", columnList = "eventTime")
})
@DynamicUpdate
public class MachineEvent {

    @Id
    @Column(nullable = false, unique = true)
    private String eventId;

    @Column(nullable = false)
    private Instant eventTime;

    @Column(nullable = false)
    private Instant receivedTime;

    @Column(nullable = false)
    private String machineId;

    private long durationMs;

    private int defectCount; // -1 for unknown

    @Version
    private Long version;

    public MachineEvent() {
    }

    public MachineEvent(String eventId, Instant eventTime, Instant receivedTime, String machineId, long durationMs,
            int defectCount) {
        this.eventId = eventId;
        this.eventTime = eventTime;
        this.receivedTime = receivedTime;
        this.machineId = machineId;
        this.durationMs = durationMs;
        this.defectCount = defectCount;
    }

    // Builder Pattern Helper
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String eventId;
        private Instant eventTime;
        private Instant receivedTime;
        private String machineId;
        private long durationMs;
        private int defectCount;

        public Builder eventId(String eventId) {
            this.eventId = eventId;
            return this;
        }

        public Builder eventTime(Instant eventTime) {
            this.eventTime = eventTime;
            return this;
        }

        public Builder receivedTime(Instant receivedTime) {
            this.receivedTime = receivedTime;
            return this;
        }

        public Builder machineId(String machineId) {
            this.machineId = machineId;
            return this;
        }

        public Builder durationMs(long durationMs) {
            this.durationMs = durationMs;
            return this;
        }

        public Builder defectCount(int defectCount) {
            this.defectCount = defectCount;
            return this;
        }

        public MachineEvent build() {
            return new MachineEvent(eventId, eventTime, receivedTime, machineId, durationMs, defectCount);
        }
    }

    // Getters and Setters
    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public Instant getEventTime() {
        return eventTime;
    }

    public void setEventTime(Instant eventTime) {
        this.eventTime = eventTime;
    }

    public Instant getReceivedTime() {
        return receivedTime;
    }

    public void setReceivedTime(Instant receivedTime) {
        this.receivedTime = receivedTime;
    }

    public String getMachineId() {
        return machineId;
    }

    public void setMachineId(String machineId) {
        this.machineId = machineId;
    }

    public long getDurationMs() {
        return durationMs;
    }

    public void setDurationMs(long durationMs) {
        this.durationMs = durationMs;
    }

    public int getDefectCount() {
        return defectCount;
    }

    public void setDefectCount(int defectCount) {
        this.defectCount = defectCount;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public boolean hasSamePayload(MachineEvent other) {
        if (other == null)
            return false;
        return this.durationMs == other.durationMs &&
                this.defectCount == other.defectCount &&
                Objects.equals(this.eventTime, other.eventTime) &&
                Objects.equals(this.machineId, other.machineId);
    }
}
