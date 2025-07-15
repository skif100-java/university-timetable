package ua.com.foxminded.university_schedule.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ua.com.foxminded.university_schedule.dto.FacultyDTO;
import ua.com.foxminded.university_schedule.dto.GroupDTO;
import ua.com.foxminded.university_schedule.dto.form.FacultyDtoForm;
import ua.com.foxminded.university_schedule.dto.form.FacultyGroupForm;
import ua.com.foxminded.university_schedule.service.FacultyService;
import ua.com.foxminded.university_schedule.service.GroupService;

@Controller
@RequestMapping("/faculty")
public class FacultyController {

    private static final String FACULTIES_VIEW = "faculty";
    private static final String FACULTY_DETAILS_VIEW = "faculty-details";
    private static final String FACULTY_CREATE_VIEW = "faculty-create";
    private static final String FACULTY_EDIT_PROFILE = "faculty-edit-profile";



    private final FacultyService facultyService;
    private final GroupService groupService;

    public FacultyController(FacultyService facultyService, GroupService groupService) {
        this.facultyService = facultyService;
        this.groupService = groupService;
    }

    @GetMapping
    public String getAll(Model model,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<FacultyDTO> facultiesPage = facultyService.findAllAsDTO(pageable);

        model.addAttribute("faculties", facultiesPage.getContent());
        model.addAttribute("totalPages", facultiesPage.getTotalPages());
        model.addAttribute("sizePage", size);
        model.addAttribute("currentPage", page);
        return FACULTIES_VIEW;
    }

    @GetMapping("/profile")
    public String getProfile(Model model, int id,
                             @RequestParam(defaultValue = "0", name = "groupPage") int groupPage,
                             @RequestParam(defaultValue = "5", name = "groupSize") int groupSize) {
        FacultyDTO facultyDTO = facultyService.findByIdAsDTO(id);

        Pageable groupPageable = PageRequest.of(groupPage,groupSize);
        Page<GroupDTO> groupsDTOPage = groupService.findAllAsDTO(groupPageable);

        model.addAttribute("groupsDTOPage", groupsDTOPage.getContent());
        model.addAttribute("groupTotalPages", groupsDTOPage.getTotalPages());
        model.addAttribute("groupSize", groupSize);
        model.addAttribute("groupPage", groupPage);

        model.addAttribute("facultyDetails", facultyDTO);
        return FACULTY_DETAILS_VIEW;
    }

    @GetMapping("/profile/edit")
    public String showUpdateForm(@RequestParam("id") int id, Model model) {
        FacultyDTO facultyDTO = facultyService.findByIdAsDTO(id);
        model.addAttribute("facultyDTO", facultyDTO);
        return FACULTY_EDIT_PROFILE;
    }

    @PostMapping("/profile/edit")
    public String updateProfile(@Valid @ModelAttribute("facultyDtoForm") FacultyDtoForm facultyDtoForm,
                                BindingResult result, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return FACULTY_EDIT_PROFILE;
        }
        facultyService.update(facultyDtoForm);
        redirectAttributes.addFlashAttribute("success", "Faculty updated successful!");
        redirectAttributes.addAttribute("id", facultyDtoForm.getId());
        return "redirect:/faculty/profile";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model, FacultyDtoForm facultyDtoForm) {
        model.addAttribute("facultyDtoForm", facultyDtoForm);
        return FACULTY_CREATE_VIEW;
    }

    @PostMapping("/create")
    public String createNewFaculty(@Valid @ModelAttribute("facultyDtoForm") FacultyDtoForm facultyDtoForm,
                                     BindingResult result,
                                     RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return FACULTY_CREATE_VIEW;
        }
        facultyService.saveNewFaculty(facultyDtoForm);
        redirectAttributes.addFlashAttribute("success", "Faculty created successful.");
        return "redirect:/faculty";
    }

    @PostMapping("/profile/add-group")
    public String addGroupToFaculty(@Valid @ModelAttribute("facultyGroupForm") FacultyGroupForm facultyGroupForm,
                                    RedirectAttributes redirectAttributes) {
        facultyService.addGroup(facultyGroupForm);
        redirectAttributes.addFlashAttribute("success", "Group added to faculty");
        redirectAttributes.addAttribute("id", facultyGroupForm.getFacultyId());
        return "redirect:/faculty/profile";
    }

    @PostMapping("/profile/remove-group")
    public String removeGroup(@Valid @ModelAttribute("facultyGroupForm") FacultyGroupForm facultyGroupForm,
                              RedirectAttributes redirectAttributes) {
        facultyService.removeGroup(facultyGroupForm);
        redirectAttributes.addFlashAttribute("success", "Group removed from Faculty.");
        redirectAttributes.addAttribute("id", facultyGroupForm.getFacultyId());
        return "redirect:/faculty/profile";
    }

    @PostMapping("/profile/delete")
    public String deleteById(@RequestParam("id") int id, RedirectAttributes redirectAttributes) {
        facultyService.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Faculty deleted successful.");
        return "redirect:/faculty";
    }
}
