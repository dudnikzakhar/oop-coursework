package ua.opnu.labwork2.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping
public class TextSearchController {
    @GetMapping("/search/events")
    public String searchEvents(@RequestParam String query) {
        return "GET /search/events OK. Шукано: " + query;

    }

    @GetMapping("/search/events/advanced")
    public String searchEventsAdvanced(@RequestParam String query, @RequestParam LocalDate date, @RequestParam String location) {
        return "GET /search/events/advanced OK. Шукано: " + query + " " + date + " " + location;

    }

    @GetMapping("/search/participants")
    public String searchParticipants(@RequestParam String query) {
        return "GET /search/participants OK. Шукано: " + query;

    }

}

