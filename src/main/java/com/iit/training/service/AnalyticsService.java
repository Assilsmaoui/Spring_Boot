package com.iit.training.service;

import com.iit.training.repository.NoteRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AnalyticsService {

    private final NoteRepository noteRepository;

    public AnalyticsService(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    public Map<String, Double> getTauxReussiteParCours(double seuilReussite) {
        List<Object[]> rows = noteRepository.getCourseSuccessStats(seuilReussite);
        Map<String, Double> rates = new LinkedHashMap<>();

        for (Object[] row : rows) {
            String coursTitre = (String) row[0];
            long total = row[1] == null ? 0L : ((Number) row[1]).longValue();
            long passed = row[2] == null ? 0L : ((Number) row[2]).longValue();

            double rate = 0.0;
            if (total > 0) {
                rate = passed * 100.0 / total;
            }
            rates.put(coursTitre, Math.round(rate * 100.0) / 100.0);
        }

        return rates;
    }
}
