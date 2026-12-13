package com.example.slotbooking.slot;

import com.example.slotbooking.user.AppUser;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.Locale;

@Entity @Table(name="slots")
public class Slot {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="resource_name", nullable=false, length=120) private String resourceName;
    @Column(name="resource_key", nullable=false, length=120) private String resourceKey;
    @Column(name="start_time", nullable=false) private Instant startTime;
    @Column(name="end_time", nullable=false) private Instant endTime;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20) private SlotStatus status;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="created_by", nullable=false) private AppUser createdBy;
    @Column(name="created_at", nullable=false, updatable=false) private Instant createdAt;
    protected Slot() {}
    public Slot(String resourceName, Instant startTime, Instant endTime, AppUser createdBy) {
        this.resourceName=resourceName.trim(); this.resourceKey=resourceName.trim().toLowerCase(Locale.ROOT); this.startTime=startTime; this.endTime=endTime; this.createdBy=createdBy; this.status=SlotStatus.AVAILABLE;
    }
    @PrePersist void onCreate() { createdAt=Instant.now(); }
    public Long getId(){return id;} public String getResourceName(){return resourceName;} public Instant getStartTime(){return startTime;} public Instant getEndTime(){return endTime;} public SlotStatus getStatus(){return status;} public void setStatus(SlotStatus status){this.status=status;} public Instant getCreatedAt(){return createdAt;}
}
