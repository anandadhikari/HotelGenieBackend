package com.genie.hotel_genie_backend.room.controller;

import com.genie.hotel_genie_backend.room.dto.RoomDto;
import com.genie.hotel_genie_backend.room.dto.RoomResponseDto;
import com.genie.hotel_genie_backend.room.model.Room;
import com.genie.hotel_genie_backend.room.service.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/rooms")
@Tag(name = "Room API", description = "Operations for managing rooms")
public class RoomController {

    @Autowired
    private RoomService roomService;

    @GetMapping("/available-rooms")
    @Operation(
            summary = "Get available rooms",
            description = "Retrieve a list of available rooms based on the provided criteria",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "List of available rooms retrieved successfully",
                            content = @Content(schema = @Schema(implementation = RoomDto.class))
                    )
            }
    )
    public ResponseEntity<?> availableRooms(
            @Parameter(
                    description = "Start date for availability (format: yyyy-MM-dd)",
                    required = true,
                    example = "2023-12-01"
            )
            @RequestParam LocalDate startDate,

            @Parameter(
                    description = "End date for availability (format: yyyy-MM-dd)",
                    required = true,
                    example = "2023-12-10"
            )
            @RequestParam LocalDate endDate,

            @Parameter(
                    description = "Minimum occupancy required for the room",
                    required = true,
                    example = "2"
            )
            @RequestParam int minOccupancy
    ) {
        List<RoomDto> availableRooms = roomService.availableRooms(startDate, endDate, minOccupancy);
        return ResponseEntity.ok(availableRooms);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Get all rooms",
            description = "Retrieve a list of all rooms",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "List of rooms retrieved successfully",
                            content = @Content(schema = @Schema(implementation = RoomResponseDto.class))
                    )
            }
    )
    public ResponseEntity<List<RoomResponseDto>> getAllRooms() {
        List<RoomResponseDto> rooms = roomService.getAllRooms();
        return ResponseEntity.ok(rooms);
    }

    @GetMapping("/{roomnr}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Get room by room number",
            description = "Retrieve a room by its room number",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Room found",
                            content = @Content(schema = @Schema(implementation = Room.class))
                    )
            }
    )
    public ResponseEntity<Room> getRoomByRoomNr(
            @Parameter(description = "Room number of the room to retrieve", required = true, example = "101")
            @PathVariable String roomnr
    ) {
        return roomService.getRoomByRoomNr(roomnr)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Create a new room",
            description = "Create a new room with the provided details",
            responses = {
                    @ApiResponse(
                            responseCode = "201",
                            description = "Room created successfully",
                            content = @Content(schema = @Schema(implementation = Room.class))
                    )
            }
    )
    public ResponseEntity<Room> createRoom(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Room details to create",
                    required = true,
                    content = @Content(schema = @Schema(implementation = Room.class))
            )
            @RequestBody Room room
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(roomService.createRoom(room));
    }

    @PutMapping("/{roomnr}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Update a room",
            description = "Update an existing room by its room number",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Room updated successfully",
                            content = @Content(schema = @Schema(implementation = Room.class))
                    )
            }
    )
    public ResponseEntity<?> updateRoom(
            @Parameter(description = "Room number of the room to update", required = true, example = "101")
            @PathVariable String roomnr,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Updated room details",
                    required = true,
                    content = @Content(schema = @Schema(implementation = Room.class))
            )
            @RequestBody Room updatedRoom
    ) {
        return roomService.updateRoom(roomnr, updatedRoom)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{roomnr}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Delete a room",
            description = "Delete a room by its room number",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Room deleted successfully"
                    )
            }
    )
    public ResponseEntity<String> deleteRoom(
            @Parameter(description = "Room number of the room to delete", required = true, example = "101")
            @PathVariable String roomnr
    ) {
        boolean deleted = roomService.deleteRoom(roomnr);
        return deleted ? ResponseEntity.ok("Room deleted successfully") : ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Room not found");
    }
}