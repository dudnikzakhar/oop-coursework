package ua.opnu.labwork2.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/analytics")
public class AnalyticsController {

    @GetMapping("/events/count")
    public String getEventsCount() {
        return "GET /analytics/events/count OK.";
    }

    @GetMapping("/participants/count")
    public String getParticipantsCount() {
        return "GET /analytics/participants/count OK.";
    }

    @GetMapping("/events/upcoming")
    public String getUpcomingEventsCount() {
        return "GET /analytics/events/upcoming OK.";
    }

    @GetMapping("/events/past")
    public String getPastEventsCount() {
        return "GET /analytics/events/past OK.";
    }

    @GetMapping("/events/by-category")
    public String getEventsByCategory() {
        return "GET /analytics/events/by-category OK.";
    }
}
