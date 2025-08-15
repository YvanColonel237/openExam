package com.OpenExam.openExam.service;

import com.OpenExam.openExam.dto.JournalTelechargementRequestDTO;
import com.OpenExam.openExam.dto.JournalTelechargementResponseDTO;
import com.OpenExam.openExam.exception.ResourceNotFoundException;
import com.OpenExam.openExam.modeles.Candidat;
import com.OpenExam.openExam.modeles.Epreuve;
import com.OpenExam.openExam.modeles.JournalTelechargement;
import com.OpenExam.openExam.repository.CandidatRepository;
import com.OpenExam.openExam.repository.EpreuveRepository;
import com.OpenExam.openExam.repository.JournalTelechargementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class JournalTelechargementService {

    private final JournalTelechargementRepository journalTelechargementRepository;
    private final CandidatRepository candidatRepository;
    private final EpreuveRepository epreuveRepository;

    public JournalTelechargementService(JournalTelechargementRepository journalTelechargementRepository,
                                        CandidatRepository candidatRepository,
                                        EpreuveRepository epreuveRepository) {
        this.journalTelechargementRepository = journalTelechargementRepository;
        this.candidatRepository = candidatRepository;
        this.epreuveRepository = epreuveRepository;
    }

    private JournalTelechargementResponseDTO convertToDto(JournalTelechargement journal) {
        if (journal == null) {
            return null;
        }
        JournalTelechargementResponseDTO dto = new JournalTelechargementResponseDTO();
        dto.setIdJournal(journal.getIdJournal());
        dto.setDateTelechargement(journal.getDateTelechargement());

        if (journal.getCandidat() != null) {
            dto.setIdCandidat(journal.getCandidat().getIdCandidat());
            // LIGNE CORRIGÉE : Accès à l'email via l'entité Utilisateur
            if (journal.getCandidat().getUtilisateur() != null) {
                dto.setEmailCandidat(journal.getCandidat().getUtilisateur().getEmailConnexion());
            }
        }
        if (journal.getEpreuve() != null) {
            dto.setCodeEpreuve(journal.getEpreuve().getCodeEpreuve());
            dto.setLibelleEpreuve(journal.getEpreuve().getLibelleEpreuve());
        }
        return dto;
    }

    private JournalTelechargement convertToEntity(JournalTelechargementRequestDTO dto) {
        JournalTelechargement journal = new JournalTelechargement();

        if (dto.getDateTelechargement() != null) {
            journal.setDateTelechargement(dto.getDateTelechargement());
        } else {
            journal.setDateTelechargement(LocalDateTime.now());
        }

        Candidat candidat = candidatRepository.findById(dto.getIdCandidat())
                .orElseThrow(() -> new ResourceNotFoundException("Candidat non trouvé avec l'ID : " + dto.getIdCandidat()));
        journal.setCandidat(candidat);

        Epreuve epreuve = epreuveRepository.findByCodeEpreuve(dto.getCodeEpreuve())
                .orElseThrow(() -> new ResourceNotFoundException("Epreuve non trouvée avec le code : " + dto.getCodeEpreuve()));
        journal.setEpreuve(epreuve);

        return journal;
    }

    @Transactional
    public JournalTelechargementResponseDTO recordDownload(JournalTelechargementRequestDTO requestDTO) {
        JournalTelechargement journalEntry = convertToEntity(requestDTO);
        JournalTelechargement savedEntry = journalTelechargementRepository.save(journalEntry);
        return convertToDto(savedEntry);
    }

    public List<JournalTelechargementResponseDTO> getAllDownloadHistory() {
        return journalTelechargementRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public Optional<JournalTelechargementResponseDTO> getDownloadHistoryById(Integer id) {
        return journalTelechargementRepository.findById(id)
                .map(this::convertToDto);
    }

    public List<JournalTelechargementResponseDTO> getDownloadHistoryByCandidat(Integer idCandidat) {
        if (!candidatRepository.existsById(idCandidat)) {
            throw new ResourceNotFoundException("Candidat non trouvé avec l'ID : " + idCandidat);
        }
        return journalTelechargementRepository.findByCandidat_IdCandidat(idCandidat).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
}