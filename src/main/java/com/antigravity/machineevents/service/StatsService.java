package com.antigravity.machineevents.service;

import com.antigravity.machineevents.model.MachineEvent;
import com.antigravity.machineevents.repository.MachineEventRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class StatsService {

    private final MachineEventRepository repository;

    public StatsService(MachineEventRepository repository) {
        this.repository = repository;
    }

    public MachineStats getMachineStats(String machineId, Instant start, Instant end) {
        List<MachineEvent> events = repository.findByMachineIdAndtimeRange(machineId, start, end);

        long totalEvents = events.size();
        long totalDefects = events.stream()
                .filter(e -> e.getDefectCount() != -1)
                .mapToInt(MachineEvent::getDefectCount)
                .sum();

        double hours = Duration.between(start, end).toMillis() / 3600000.0;
        if (hours == 0)
            hours = 1.0; // Avoid divide by zero for tiny windows

        double avgDefects = (totalEvents == 0) ? 0.0 : (double) totalDefects / hours;

        String status = avgDefects < 2.0 ? "Healthy" : "Warning";

        return new MachineStats(totalEvents, totalDefects, avgDefects, status);
    }

    public List<TopDefectLine> getTopDefectLines(Instant start, Instant end, int limit) {
        // Query returns Object[]: {machineId, totalDefects, eventCount}
        List<Object[]> results = repository.findTopDefectLines(start, end);

        List<TopDefectLine> lines = new ArrayList<>();
        for (int i = 0; i < Math.min(results.size(), limit); i++) {
            Object[] row = results.get(i);
            String lineId = (String) row[0];
            long totalDefects = ((Number) row[1]).longValue();
            long eventCount = ((Number) row[2]).longValue();

            double defectPercent = eventCount == 0 ? 0 : (double) totalDefects * 100.0 / eventCount;
            BigDecimal roundedPercent = BigDecimal.valueOf(defectPercent).setScale(2, RoundingMode.HALF_UP);

            lines.add(new TopDefectLine(lineId, totalDefects, eventCount, roundedPercent.doubleValue()));
        }
        return lines;
    }

    public static class MachineStats {
        private final long totalEvents;
        private final long totalDefects;
        private final double avgDefectsPerHour;
        private final String status;

        public MachineStats(long totalEvents, long totalDefects, double avgDefectsPerHour, String status) {
            this.totalEvents = totalEvents;
            this.totalDefects = totalDefects;
            this.avgDefectsPerHour = avgDefectsPerHour;
            this.status = status;
        }

        public long getTotalEvents() {
            return totalEvents;
        }

        public long getTotalDefects() {
            return totalDefects;
        }

        public double getAvgDefectsPerHour() {
            return avgDefectsPerHour;
        }

        public String getStatus() {
            return status;
        }
    }

    public static class TopDefectLine {
        private final String lineId;
        private final long totalDefects;
        private final long eventCount;
        private final double defectsPercent;

        public TopDefectLine(String lineId, long totalDefects, long eventCount, double defectsPercent) {
            this.lineId = lineId;
            this.totalDefects = totalDefects;
            this.eventCount = eventCount;
            this.defectsPercent = defectsPercent;
        }

        public String getLineId() {
            return lineId;
        }

        public long getTotalDefects() {
            return totalDefects;
        }

        public long getEventCount() {
            return eventCount;
        }

        public double getDefectsPercent() {
            return defectsPercent;
        }
    }
}
