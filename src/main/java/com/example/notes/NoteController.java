package com.example.notes;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/")
public class NoteController {

    private final NoteRepository noteRepository;

    public NoteController(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    @GetMapping
    public String index(Model model) {
        List<Note> notes = noteRepository.findAllByOrderByUpdatedAtDesc();
        model.addAttribute("notes", notes);
        model.addAttribute("newNote", new Note());
        return "index";
    }

    @PostMapping("/notes")
    public String createNote(@Valid @ModelAttribute("newNote") Note note,
                             BindingResult result,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("notes", noteRepository.findAllByOrderByUpdatedAtDesc());
            model.addAttribute("showAddForm", true);
            return "index";
        }
        noteRepository.save(note);
        redirectAttributes.addFlashAttribute("successMessage", "Note added!");
        return "redirect:/";
    }

    @PostMapping("/notes/{id}/update")
    public String updateNote(@PathVariable Long id,
                             @Valid @ModelAttribute Note note,
                             BindingResult result,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("notes", noteRepository.findAllByOrderByUpdatedAtDesc());
            model.addAttribute("newNote", new Note());
            model.addAttribute("editingId", id);
            return "index";
        }
        Note existing = noteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid note id: " + id));
        existing.setTitle(note.getTitle());
        existing.setContent(note.getContent());
        noteRepository.save(existing);
        redirectAttributes.addFlashAttribute("successMessage", "Note updated!");
        return "redirect:/";
    }

    @PostMapping("/notes/{id}/delete")
    public String deleteNote(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        noteRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Note deleted.");
        return "redirect:/";
    }
}
