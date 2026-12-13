package com.example.slotbooking.slot;

import com.example.slotbooking.user.CurrentUser;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/slots")
public class SlotController {
    private final SlotService service;
    public SlotController(SlotService service) { this.service=service; }
    @GetMapping public List<SlotDtos.SlotResponse> list(@RequestParam(defaultValue="false") boolean availableOnly) { return service.list(availableOnly); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasRole('MANAGER')")
    public SlotDtos.SlotResponse create(@Valid @RequestBody SlotDtos.CreateSlotRequest request, @AuthenticationPrincipal CurrentUser user) { return service.create(request, user.id()); }
    @PatchMapping("/{id}/block") @PreAuthorize("hasRole('MANAGER')") public SlotDtos.SlotResponse block(@PathVariable Long id) { return service.setBlocked(id, true); }
    @PatchMapping("/{id}/unblock") @PreAuthorize("hasRole('MANAGER')") public SlotDtos.SlotResponse unblock(@PathVariable Long id) { return service.setBlocked(id, false); }
}
