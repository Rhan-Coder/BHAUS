package com.cituccs.bhaus.service;

import com.cituccs.bhaus.dto.Dtos.*;
import com.cituccs.bhaus.entity.*;
import com.cituccs.bhaus.exception.ApiException;
import com.cituccs.bhaus.repository.*;
import com.cituccs.bhaus.security.Access;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoomService {
    private final RoomRepository rooms;
    private final UserRepository users;

    public RoomService(RoomRepository rooms, UserRepository users) {
        this.rooms = rooms;
        this.users = users;
    }

    private Room find(Long id) {
        return rooms.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Room not found"));
    }

    private int checkCapacity(Integer c) {
        if (c == null || c < 1 || c > 20) throw ApiException.bad("Capacity must be between 1 and 20");
        return c;
    }

    // every room with its tenants, e.g. Room 101 -> 3/4
    public List<RoomDto> list() {
        List<User> tenants = users.findByRoleOrderByFullName(Role.TENANT);
        return rooms.findAll(Sort.by("roomNo")).stream().map(r -> {
            List<OccupantDto> in = tenants.stream()
                    .filter(t -> t.room != null && t.room.id.equals(r.id))
                    .map(OccupantDto::from).toList();
            return new RoomDto(r.id, r.roomNo, r.capacity, r.monthlyRate, r.available, in.size(), in);
        }).toList();
    }

    // all rooms for the register form (full ones are shown as Full)
    public List<RoomOptionDto> options() {
        return list().stream()
                .map(r -> new RoomOptionDto(r.id(), r.roomNo(), r.capacity(), r.occupied(), r.available()))
                .toList();
    }

    public void create(RoomForm f) {
        if (Access.blank(f.roomNo())) throw ApiException.bad("Room number is required");
        int cap = checkCapacity(f.capacity());
        String no = f.roomNo().trim();
        if (rooms.findByRoomNo(no).isPresent())
            throw new ApiException(HttpStatus.CONFLICT, "Room " + no + " already exists");
        Room room = new Room(no, cap, f.monthlyRate());
        room.available = f.available() == null || f.available();
        rooms.save(room);
    }

    public void update(Long id, RoomForm f) {
        Room r = find(id);
        if (f.capacity() != null) {
            int cap = checkCapacity(f.capacity());
            long occupied = users.countByRoomIdAndRole(id, Role.TENANT);
            if (cap < occupied)
                throw ApiException.bad("Room " + r.roomNo + " has " + occupied + " tenant(s). Move some out before lowering the capacity");
            r.capacity = cap;
        }
        if (f.available() != null) r.available = f.available();
        if (f.monthlyRate() != null) r.monthlyRate = f.monthlyRate();
        rooms.save(r);
    }

    public void delete(Long id) {
        Room r = find(id);
        long occupied = users.countByRoomIdAndRole(id, Role.TENANT);
        if (occupied > 0)
            throw ApiException.bad("Room " + r.roomNo + " still has " + occupied + " tenant(s). Move them to another room first");
        rooms.delete(r);
    }

    // move a tenant to another room (needs a free slot)
    public void move(MoveForm f) {
        if (f.tenantId() == null || f.roomId() == null) throw ApiException.bad("Choose a tenant and a room");
        User t = users.findById(f.tenantId()).filter(u -> u.role == Role.TENANT)
                .orElseThrow(() -> ApiException.bad("Tenant not found"));
        Room to = find(f.roomId());
        if (!to.available) throw ApiException.bad("Room " + to.roomNo + " is unavailable");
        if (users.countByRoomIdAndRole(to.id, Role.TENANT) >= to.capacity)
            throw ApiException.bad("Room " + to.roomNo + " is full");
        t.room = to;
        users.save(t);
    }
}
