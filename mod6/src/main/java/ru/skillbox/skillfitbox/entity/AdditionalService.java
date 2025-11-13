package ru.skillbox.skillfitbox.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "services")
public class AdditionalService {
    
    @Id
    private String id;
    private String name;
    @Column(name = "created_datetime")
    private LocalDateTime createdDatetime;
    @Column(name = "updated_datetime")
    private LocalDateTime updatedDatetime;

    @ManyToMany(mappedBy = "services", fetch = FetchType.LAZY)
    private List<Client> clients;
}
