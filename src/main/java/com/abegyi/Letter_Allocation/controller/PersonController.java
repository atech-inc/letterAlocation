package com.abegyi.Letter_Allocation.controller;

import com.abegyi.Letter_Allocation.entity.Person;
import com.abegyi.Letter_Allocation.enums.Gender;
import com.abegyi.Letter_Allocation.enums.Verification;
import com.abegyi.Letter_Allocation.service.PersonService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/people")
public class PersonController {
    private final PersonService personService;

    public PersonController(PersonService personService){
        this.personService = personService;
    }

    private void loadDropdowns(Model model){
        model.addAttribute("verification", Verification.values());
        model.addAttribute("genders", Gender.values());
    }


    @GetMapping
    public String list(@RequestParam(required = false) String search, Model model){
        model.addAttribute("people", personService.searchPeople(search));
        model.addAttribute("search", search);   // keeps the text in the search box
        return "people/list";
    }


    @GetMapping("/new")
    public String showForm(Model model){
        Person person = new Person();
        model.addAttribute("person", person);
        loadDropdowns(model);
        return "people/form";
    }

    @PostMapping("/save")
    public String createPerson(@Valid @ModelAttribute Person person, BindingResult result, Model model, RedirectAttributes redirectAttributes){
        if (result.hasErrors()) {
            loadDropdowns(model);
            return "people/form";
        }
        try {
            personService.createPerson(person);
            redirectAttributes.addFlashAttribute("success", "person saved");
            return  "redirect:/people";
        }catch (IllegalArgumentException e){
            model.addAttribute("error", e.getMessage());
            loadDropdowns(model);
            return "people/form";
        }
    }


    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Integer id, Model model, RedirectAttributes redirectAttributes){
        try {
            model.addAttribute("person", personService.getPersonById(id));
            loadDropdowns(model);
            return "people/form";
        }catch (IllegalArgumentException e){
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/people";
        }

    }


    @PostMapping("/{id}/edit")
    public String updatePerson(@PathVariable Integer id, @Valid @ModelAttribute Person person, BindingResult result, Model model, RedirectAttributes redirectAttributes){
        person.setPersonId(id);
        if (result.hasErrors()) {
            loadDropdowns(model);
            return "people/form";
        }
        try {
            personService.updatePerson(person);
            redirectAttributes.addFlashAttribute("success", "person updated");
            return "redirect:/people";
        }catch (IllegalArgumentException e){
            model.addAttribute("error", e.getMessage());
            model.addAttribute("person", person);
            loadDropdowns(model);
            return "people/form";
        }
    }


    @PostMapping("/{id}/delete")
    public String deletePerson(@PathVariable Integer id, RedirectAttributes redirectAttributes){
        personService.deletePerson(id);
        redirectAttributes.addFlashAttribute("success", "person deleted");
        return "redirect:/people";
    }

    @GetMapping("/test")
    public String test(Model model) {
        model.addAttribute("person", new Person());
        model.addAttribute("genders", Gender.values());
        loadDropdowns(model);
        return "people/test";
    }
}
