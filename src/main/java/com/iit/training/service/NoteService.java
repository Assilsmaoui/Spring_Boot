package com.iit.training.service;

import com.iit.training.entity.Note;
import com.iit.training.entity.Etudiant;
import com.iit.training.entity.Cours;
import com.iit.training.dto.NoteDTO;
import com.iit.training.repository.NoteRepository;
import com.iit.training.repository.EtudiantRepository;
import com.iit.training.repository.CoursRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class NoteService {
    
    @Autowired
    private NoteRepository noteRepository;
    
    @Autowired
    private EtudiantRepository etudiantRepository;
    
    @Autowired
    private CoursRepository coursRepository;
    
    // === MÉTHODES AVEC ENTITÉ ===
    
    public Note saveNote(Note note) {
        // Validation de la note
        if (note.getValeur() == null) {
            throw new RuntimeException("La valeur de la note est obligatoire");
        }
        if (note.getValeur() < 0 || note.getValeur() > 20) {
            throw new RuntimeException("La note doit être comprise entre 0 et 20");
        }
        if (note.getEtudiant() == null) {
            throw new RuntimeException("L'étudiant est obligatoire");
        }
        if (note.getCours() == null) {
            throw new RuntimeException("Le cours est obligatoire");
        }
        
        // Vérifier la date
        if (note.getDateEvaluation() == null) {
            note.setDateEvaluation(LocalDate.now());
        }
        
        return noteRepository.save(note);
    }
    
    @Transactional(readOnly = true)
    public List<Note> getAllNotes() {
        return noteRepository.findAll();
    }
    
    @Transactional(readOnly = true)
    public Optional<Note> getNoteById(Long id) {
        return noteRepository.findById(id);
    }
    
    public Note updateNote(Long id, Note noteDetails) {
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Note non trouvée avec l'id: " + id));
        
        // Validation
        if (noteDetails.getValeur() != null) {
            if (noteDetails.getValeur() < 0 || noteDetails.getValeur() > 20) {
                throw new RuntimeException("La note doit être comprise entre 0 et 20");
            }
            note.setValeur(noteDetails.getValeur());
        }
        
        if (noteDetails.getDateEvaluation() != null) {
            note.setDateEvaluation(noteDetails.getDateEvaluation());
        }
        
        return noteRepository.save(note);
    }
    
    public void deleteNote(Long id) {
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Note non trouvée avec l'id: " + id));
        noteRepository.delete(note);
    }
    
    @Transactional(readOnly = true)
    public List<Note> getNotesByEtudiant(Long etudiantId) {
        return noteRepository.findByEtudiantId(etudiantId);
    }
    
    @Transactional(readOnly = true)
    public List<Note> getNotesByCours(String coursCode) {
        return noteRepository.findByCoursCode(coursCode);
    }
    
    public Double calculerMoyenneCours(String coursCode) {
        List<Note> notes = noteRepository.findByCoursCode(coursCode);
        if (notes.isEmpty()) {
            return 0.0;
        }
        
        double somme = notes.stream()
                .mapToDouble(Note::getValeur)
                .sum();
        
        return Math.round((somme / notes.size()) * 100.0) / 100.0;
    }
    
    public Double calculerMoyenneGeneraleEtudiant(Long etudiantId) {
        List<Note> notes = noteRepository.findByEtudiantId(etudiantId);
        if (notes.isEmpty()) {
            return 0.0;
        }
        
        double sommePonderee = 0.0;
        int sommeCoefficients = 0;
        
        for (Note note : notes) {
            if (note.getCours() != null && note.getCours().getCoefficient() != null) {
                sommePonderee += note.getValeur() * note.getCours().getCoefficient();
                sommeCoefficients += note.getCours().getCoefficient();
            } else {
                // Si le cours n'a pas de coefficient, on considère coefficient = 1
                sommePonderee += note.getValeur();
                sommeCoefficients += 1;
            }
        }
        
        if (sommeCoefficients == 0) {
            return 0.0;
        }
        
        return Math.round((sommePonderee / sommeCoefficients) * 100.0) / 100.0;
    }
    
    public Double calculerTauxReussiteCours(String coursCode) {
        List<Note> notes = noteRepository.findByCoursCode(coursCode);
        if (notes.isEmpty()) {
            return 0.0;
        }
        
        long nombreReussis = notes.stream()
                .filter(note -> note.getValeur() >= 10.0)
                .count();
        
        double taux = (double) nombreReussis / notes.size() * 100.0;
        return Math.round(taux * 100.0) / 100.0;
    }
    
    // === MÉTHODES AVEC DTO ===
    
    @Transactional(readOnly = true)
    public NoteDTO convertToDTO(Note note) {
        if (note == null) {
            return null;
        }
        
        return new NoteDTO(
            note.getId(),
            note.getValeur(),
            note.getEtudiant() != null ? note.getEtudiant().getId() : null,
            note.getEtudiant() != null ? note.getEtudiant().getNom() + " " + note.getEtudiant().getPrenom() : null,
            note.getEtudiant() != null ? note.getEtudiant().getMatricule() : null,
            note.getCours() != null ? note.getCours().getCode() : null,
            note.getCours() != null ? note.getCours().getTitre() : null,
            note.getDateEvaluation()
        );
    }
    
    public Note convertToEntity(NoteDTO noteDTO) {
        if (noteDTO == null) {
            return null;
        }
        
        Note note = new Note();
        note.setId(noteDTO.getId());
        note.setValeur(noteDTO.getValeur());
        note.setDateEvaluation(
            noteDTO.getDateEvaluation() != null ? noteDTO.getDateEvaluation() : LocalDate.now()
        );
        
        // Charger les entités associées
        if (noteDTO.getEtudiantId() != null) {
            Etudiant etudiant = etudiantRepository.findById(noteDTO.getEtudiantId())
                    .orElseThrow(() -> new RuntimeException("Étudiant non trouvé avec l'id: " + noteDTO.getEtudiantId()));
            note.setEtudiant(etudiant);
        }
        
        if (noteDTO.getCoursCode() != null) {
            Cours cours = coursRepository.findById(noteDTO.getCoursCode())
                    .orElseThrow(() -> new RuntimeException("Cours non trouvé avec le code: " + noteDTO.getCoursCode()));
            note.setCours(cours);
        }
        
        return note;
    }
    
    @Transactional(readOnly = true)
    public List<NoteDTO> getAllNotesDTO() {
        return noteRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public Optional<NoteDTO> getNoteDTOById(Long id) {
        return noteRepository.findById(id)
                .map(this::convertToDTO);
    }
    
    public NoteDTO saveNoteDTO(NoteDTO noteDTO) {
        // Validation
        if (noteDTO.getValeur() == null) {
            throw new RuntimeException("La valeur de la note est obligatoire");
        }
        if (noteDTO.getValeur() < 0 || noteDTO.getValeur() > 20) {
            throw new RuntimeException("La note doit être comprise entre 0 et 20");
        }
        if (noteDTO.getEtudiantId() == null) {
            throw new RuntimeException("L'étudiant est obligatoire");
        }
        if (noteDTO.getCoursCode() == null) {
            throw new RuntimeException("Le cours est obligatoire");
        }
        
        // Vérifier si l'étudiant est inscrit au cours (optionnel mais recommandé)
        // Vous pourriez ajouter une vérification ici
        
        Note note = convertToEntity(noteDTO);
        Note savedNote = saveNote(note);
        return convertToDTO(savedNote);
    }
    
    public NoteDTO updateNoteDTO(Long id, NoteDTO noteDTO) {
        // Vérifier que l'ID correspond
        if (!id.equals(noteDTO.getId())) {
            throw new RuntimeException("L'ID dans l'URL ne correspond pas à l'ID de la note");
        }
        
        Note note = convertToEntity(noteDTO);
        Note updatedNote = updateNote(id, note);
        return convertToDTO(updatedNote);
    }
    
    @Transactional(readOnly = true)
    public List<NoteDTO> getNotesByEtudiantDTO(Long etudiantId) {
        return noteRepository.findByEtudiantId(etudiantId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<NoteDTO> getNotesByCoursDTO(String coursCode) {
        return noteRepository.findByCoursCode(coursCode)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    // Méthode utilitaire pour créer une note directement
    public NoteDTO createNote(Long etudiantId, String coursCode, Double valeur) {
        NoteDTO noteDTO = new NoteDTO();
        noteDTO.setEtudiantId(etudiantId);
        noteDTO.setCoursCode(coursCode);
        noteDTO.setValeur(valeur);
        noteDTO.setDateEvaluation(LocalDate.now());
        
        return saveNoteDTO(noteDTO);
    }
}