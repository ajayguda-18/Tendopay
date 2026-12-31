package com.samplebank.card;

import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/cards")
class CardController {
    private final CardService cards;
    private final PinService pins;

    CardController(CardService cards, PinService pins) {
        this.cards = cards;
        this.pins = pins;
    }
    @PostMapping
    CardService.Issued issue(@Valid @RequestBody CardService.Issue request) {
        return cards.issue(request);
    }
    @GetMapping("/{id}")
    CardService.View view(@PathVariable String id) {
        return cards.view(id);
    }
    @PostMapping("/{id}/pin")
    Map<String,String> setup(@PathVariable String id, @Valid @RequestBody PinService.Setup form) {
        pins.setup(id,form);
        return Map.of("status","PIN_SET");
    }
}
