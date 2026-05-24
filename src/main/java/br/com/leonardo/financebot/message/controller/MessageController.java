package br.com.leonardo.financebot.message.controller;

import br.com.leonardo.financebot.message.dto.ParseMessageRequestDTO;
import br.com.leonardo.financebot.message.dto.ParsedMessageResponseDTO;
import br.com.leonardo.financebot.message.dto.ProcessedMessageResponseDTO;
import br.com.leonardo.financebot.message.service.MessageParserService;
import br.com.leonardo.financebot.message.service.MessageProcessorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageParserService parserService;
    private final MessageProcessorService processorService;

    @PostMapping("/parse")
    public ResponseEntity<ParsedMessageResponseDTO> parse(@RequestBody @Valid ParseMessageRequestDTO dto) {
        return ResponseEntity.ok(parserService.parse(dto));
    }

    @PostMapping("/process")
    public ResponseEntity<ProcessedMessageResponseDTO> process(@RequestBody @Valid ParseMessageRequestDTO dto) {
        return ResponseEntity.status(201).body(processorService.process(dto));
    }
}
