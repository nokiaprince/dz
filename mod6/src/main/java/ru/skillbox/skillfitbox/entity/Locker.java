package ru.skillbox.skillfitbox.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "lockers")
public class Locker {
    
    @Id
    @GeneratedValue
    @UuidGenerator
    private UUID id;
    private Integer number;
    @OneToOne(mappedBy = "locker", fetch = FetchType.LAZY)
    private Client client;
    @Column(name = "created_datetime")
    private LocalDateTime createdDatetime;
    @Column(name = "updated_datetime")
    private LocalDateTime updatedDatetime;
}
