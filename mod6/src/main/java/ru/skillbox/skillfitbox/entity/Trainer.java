package ru.skillbox.skillfitbox.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "trainers")
public class Trainer {
    
    @Id
    @GeneratedValue
    @UuidGenerator
    private UUID id;
    private String surname;
    private String name;
    private String patronymic;
    private String phone;
    @Enumerated(EnumType.STRING)
    private TrainerStatus status;
    @Column(name = "created_datetime")
    private LocalDateTime createdDatetime;
    @Column(name = "updated_datetime")
    private LocalDateTime updatedDatetime;

    @OneToMany(mappedBy = "trainer", fetch = FetchType.LAZY)
    private List<Client> clients;
}
