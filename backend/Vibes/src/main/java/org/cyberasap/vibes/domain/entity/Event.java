package org.cyberasap.vibes.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 2000)
    private String imageLink;

    private String name;

    @Column(length = 4000)
    private String description;

    @ManyToOne
    @JoinColumn(name = "location_id")
    private Location location;

    private Long duration;

    private Date date;

    private Integer seats; // max seats
}
