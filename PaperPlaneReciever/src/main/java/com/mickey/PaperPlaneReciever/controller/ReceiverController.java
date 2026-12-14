package com.mickey.PaperPlaneReciever.controller;

import com.mickey.PaperPlaneReciever.entity.ComposeEmail;
import com.mickey.PaperPlaneReciever.entity.Email;
import com.mickey.PaperPlaneReciever.service.ReceiverService;
import jakarta.validation.Valid;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class ReceiverController {
    private final ReceiverService receiverService;
    private final RestTemplate restTemplate;

    public ReceiverController(ReceiverService receiverService, RestTemplate restTemplate) {
        this.receiverService = receiverService;
        this.restTemplate = restTemplate;
    }

    @PostMapping("/sendMail")
    public String sendMail(@Valid @ModelAttribute("email") ComposeEmail email, RedirectAttributes model) {
        String url = "http://localhost:8081/api/sendmail";

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<ComposeEmail> entity = new HttpEntity<>(email, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            if (response.getStatusCode().is2xxSuccessful()) {
                model.addFlashAttribute("success", "Email sent Successfully");
            } else {
                model.addFlashAttribute("failed", "Email sent Failed");
            }
        } catch (RestClientResponseException exception) {
            model.addFlashAttribute("error", "Email sending failed: " + exception.getStatusCode());
        } catch (RestClientException exception) {
            model.addFlashAttribute("error", "Could not connect to the mail service.");
        }
        model.addFlashAttribute("emailList", receiverService.getInboxEmails());
        model.addFlashAttribute("activeFolder", "inbox");
        return "redirect:/inbox";
    }

    @GetMapping({"/", "/inbox"})
    public String inbox(Model model) {
        List<Email> emailList = receiverService.getInboxEmails();
        model.addAttribute("emailList", emailList);
        model.addAttribute("activeFolder", "inbox");
        return "inbox";
    }

    @GetMapping("/sent")
    public String sent(Model model) {
        List<Email> emailList = receiverService.getSentEmails();
        model.addAttribute("emailList", emailList);
        model.addAttribute("activeFolder", "sent");
        return "inbox";
    }

    @GetMapping("/trash")
    public String trash(Model model) {
        List<Email> emailList = receiverService.getTrashEmails();
        model.addAttribute("emailList", emailList);
        model.addAttribute("activeFolder", "trash");
        return "inbox";
    }

    @GetMapping("/api/inbox/count")
    @ResponseBody
    public int getInboxCount() {
        return receiverService.getInboxEmails().size();
    }
}
