package com.iit.training.service;

import com.iit.training.entity.Inscription;
import com.iit.training.repository.InscriptionRepository;
import com.iit.training.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final UtilisateurRepository utilisateurRepository;
    private final InscriptionRepository inscriptionRepository;

    public DashboardService(UtilisateurRepository utilisateurRepository, InscriptionRepository inscriptionRepository) {
        this.utilisateurRepository = utilisateurRepository;
        this.inscriptionRepository = inscriptionRepository;
    }

    public long getTotalUsers() {
        return utilisateurRepository.count();
    }

    public long getTotalOrders() {
        return inscriptionRepository.count();
    }

    public Map<String, Long> getOrdersByStatus() {
        Map<String, Long> counts = new LinkedHashMap<>();
        counts.put("pending", inscriptionRepository.countByStatut(Inscription.StatutInscription.EN_ATTENTE));
        counts.put("completed", inscriptionRepository.countByStatut(Inscription.StatutInscription.CONFIRMEE));
        counts.put("cancelled", inscriptionRepository.countByStatut(Inscription.StatutInscription.ANNULEE));
        return counts;
    }

    public Map<String, Long> getOrdersLastDays(int days) {
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(Math.max(days - 1, 0));

        List<Object[]> rows = inscriptionRepository.countByDateBetween(start, end);
        Map<LocalDate, Long> byDate = new LinkedHashMap<>();
        for (int i = 0; i < days; i++) {
            byDate.put(start.plusDays(i), 0L);
        }

        for (Object[] row : rows) {
            LocalDate date = (LocalDate) row[0];
            Long count = (Long) row[1];
            byDate.put(date, count);
        }

        Map<String, Long> result = new LinkedHashMap<>();
        for (Map.Entry<LocalDate, Long> e : byDate.entrySet()) {
            result.put(e.getKey().toString(), e.getValue());
        }
        return result;
    }
}
