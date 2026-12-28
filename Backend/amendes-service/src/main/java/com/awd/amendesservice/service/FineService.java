package com.awd.amendesservice.service;

import com.awd.amendesservice.config.RabbitMQConfig;
import com.awd.amendesservice.dto.FineNotificationDTO;
import com.awd.amendesservice.entity.Fine;
import com.awd.amendesservice.enums.FineStatus;
import com.awd.amendesservice.repository.FineRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FineService {

    @Autowired
    private FineRepository fineRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    public Fine createFine(Fine fine) {
        fine.setCreatedAt(LocalDateTime.now());
        if (fine.getStatus() == null) {
            fine.setStatus(FineStatus.UNPAID);
        }
        Fine saved = fineRepository.save(fine);

        // asynchrone : Notifications cree la notification FINE_CREATED
        rabbitTemplate.convertAndSend(RabbitMQConfig.FINE_QUEUE,
                new FineNotificationDTO(saved.getUserId(), "bibliotheque@esprit.tn",
                        "Nouvelle amende de " + saved.getAmount() + " DT : " + saved.getReason()));
        return saved;
    }

    public List<Fine> getAllFines() {
        return fineRepository.findAll();
    }

    public List<Fine> getFinesByUserId(Long userId) {
        return fineRepository.findByUserId(userId);
    }

    public Fine getFineById(Long id) {
        return fineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Amende introuvable avec id : " + id));
    }

    public Fine cancelFine(Long id) {
        Fine fine = getFineById(id);
        if (fine.getStatus() == FineStatus.PAID) {
            throw new RuntimeException("Impossible d'annuler une amende déjà payée !");
        }
        fine.setStatus(FineStatus.CANCELLED);
        return fineRepository.save(fine);
    }

    public Fine applyLateFee(Long id, int daysOverdue) {
        Fine fine = getFineById(id);
        if (fine.getStatus() != FineStatus.UNPAID) {
            throw new RuntimeException("La pénalité s'applique uniquement aux amendes UNPAID !");
        }
        fine.calculateLateFee(daysOverdue);
        return fineRepository.save(fine);
    }

    public void deleteFine(Long id) {
        Fine fine = getFineById(id);
        fineRepository.delete(fine);   // cascade ALL : supprime aussi ses paiements
    }
}