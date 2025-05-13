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

    private String imageLink;

    private String name;

    @ManyToOne
    @JoinColumn(name = "location_id")
    private Location location;

    private Long duration;

    private Date date;

    private Integer seats;

    private boolean hasSeat;
}
