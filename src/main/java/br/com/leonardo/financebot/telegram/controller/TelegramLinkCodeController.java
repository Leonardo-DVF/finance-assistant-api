package br.com.leonardo.financebot.telegram.controller;

import br.com.leonardo.financebot.telegram.dto.CreateTelegramLinkCodeDTO;
import br.com.leonardo.financebot.telegram.dto.TelegramLinkCodeResponseDTO;
import br.com.leonardo.financebot.telegram.service.TelegramLinkCodeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/telegram/link-codes")
@RequiredArgsConstructor
public class TelegramLinkCodeController {

    private final TelegramLinkCodeService service;

    @PostMapping
    public ResponseEntity<TelegramLinkCodeResponseDTO> create(@RequestBody @Valid CreateTelegramLinkCodeDTO dto) {
        return ResponseEntity.status(201).body(service.create(dto.userId()));
    }
}
