package com.example.slotbooking.booking;

import com.example.slotbooking.slot.Slot;
import com.example.slotbooking.user.AppUser;
import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="bookings")
public class Booking {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @OneToOne(fetch=FetchType.LAZY) @JoinColumn(name="slot_id", nullable=false, unique=true) private Slot slot;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="user_id", nullable=false) private AppUser user;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20) private BookingStatus status;
    @Column(name="booked_at", nullable=false, updatable=false) private Instant bookedAt;
    protected Booking() {}
    public Booking(Slot slot, AppUser user) { this.slot=slot; this.user=user; this.status=BookingStatus.CONFIRMED; }
    @PrePersist void onCreate(){bookedAt=Instant.now();}
    public Long getId(){return id;} public Slot getSlot(){return slot;} public AppUser getUser(){return user;} public BookingStatus getStatus(){return status;} public Instant getBookedAt(){return bookedAt;}
}
