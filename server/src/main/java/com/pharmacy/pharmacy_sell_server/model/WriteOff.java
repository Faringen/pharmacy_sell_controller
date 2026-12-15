package com.pharmacy.pharmacy_sell_server.model;

import com.pharmacy.pharmacy_sell_server.model.enums.WriteOffReason;
import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "write_offs")

@NoArgsConstructor
@Getter
@Setter
public class WriteOff {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "batch_id")
    private Batch batch;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Positive
    @Column(nullable = false)
    private int quantity;

    @Enumerated(EnumType.STRING)
    private WriteOffReason reason;

    @Column(name = "written_at")
    private LocalDateTime writeOffTime;

}
