package ua.opnu.labwork2.registration.model;

import jakarta.persistence.*;
import ua.opnu.labwork2.event.model.Event;
import ua.opnu.labwork2.participant.model.Participant;
import ua.opnu.labwork2.registration.Status;

import java.time.LocalDate;

@Entity
@Table(name = "registrations")
public class Registration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "registration_date")
    private LocalDate registrationDate;

    @Column(name = "status")
    private Status status;

    @ManyToOne
    @JoinColumn(name = "participant_id")
    private Participant participant;

    @ManyToOne
    @JoinColumn(name = "event_id")
    private Event event;

    public Registration(Long id, LocalDate registrationDate, Status status) {
        this.id = id;
        this.registrationDate = registrationDate;
        this.status = status;
    }

    public Registration() {}

    public Long getId() {
        return id;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public Status getStatus() {
        return status;
    }

    public Participant getParticipant() {
        return participant;
    }

    public Event getEvent() {
        return event;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setRegistrationDate(LocalDate registrationDate) {
        this.registrationDate = registrationDate;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public void setParticipant(Participant participant) {
        this.participant = participant;
    }

    public void setEvent(Event event) {
        this.event = event;
    }
}