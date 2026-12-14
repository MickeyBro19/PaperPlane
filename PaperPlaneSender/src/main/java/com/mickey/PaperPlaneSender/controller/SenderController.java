package com.mickey.PaperPlaneSender.controller;

import com.mickey.PaperPlaneSender.entity.Sender;
import com.mickey.PaperPlaneSender.service.SenderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class SenderController {
    private final SenderService senderService;

    public SenderController(SenderService senderService) {
        this.senderService = senderService;
    }

    @GetMapping("/")
    public String emailForm(Model model) {
        model.addAttribute("sender", new Sender());
        return "SenderForm";
    }

    @PostMapping("/sendmail")
    public String sendMail(@Valid @ModelAttribute("sender") Sender sender, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "SenderForm";
        }
        senderService.sendMail(sender);
        return "success";
    }

    @PostMapping("/api/sendmail")
    @ResponseBody
    public ResponseEntity<String> sendMailApi(@Valid @RequestBody Sender sender) {
        senderService.sendMail(sender);
        return ResponseEntity.ok("Email sent successfully");
    }
}