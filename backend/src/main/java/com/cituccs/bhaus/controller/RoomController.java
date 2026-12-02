package com.cituccs.bhaus.controller;

import com.cituccs.bhaus.dto.Dtos.*;
import com.cituccs.bhaus.security.Access;
import com.cituccs.bhaus.service.RoomService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {
    private final RoomService service;

    public RoomController(RoomService service) { this.service = service; }

    @GetMapping
    public List<RoomDto> list(@RequestAttribute("role") String role) {
        Access.requireAdmin(role);
        return service.list();
    }

    @PostMapping
    public Map<String, Boolean> create(@RequestAttribute("role") String role, @RequestBody RoomForm form) {
        Access.requireAdmin(role);
        service.create(form);
        return Map.of("ok", true);
    }

    @PatchMapping("/{id}")
    public Map<String, Boolean> update(@PathVariable Long id, @RequestAttribute("role") String role,
                                       @RequestBody RoomForm form) {
        Access.requireAdmin(role);
        service.update(id, form);
        return Map.of("ok", true);
    }

    @PatchMapping("/move")
    public Map<String, Boolean> move(@RequestAttribute("role") String role, @RequestBody MoveForm form) {
        Access.requireAdmin(role);
        service.move(form);
        return Map.of("ok", true);
    }

    @DeleteMapping("/{id}")
    public Map<String, Boolean> delete(@PathVariable Long id, @RequestAttribute("role") String role) {
        Access.requireAdmin(role);
        service.delete(id);
        return Map.of("ok", true);
    }
}
