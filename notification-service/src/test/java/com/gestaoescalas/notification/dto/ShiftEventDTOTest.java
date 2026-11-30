package com.gestaoescalas.notification.dto;


import com.gestaoescalas.notification.enums.ShiftEventType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class ShiftEventDTOTest {

    private JsonMapper objectMapper;

    @BeforeEach
    void setUp(){

        objectMapper = JsonMapper.builder().build();
    }

    @Test
    void shouldDeserializeJsonToShiftEventDTO(){

        String json = """
                {
                    "eventType": "SHIFT_CANCELLED",
                    "shiftId": 10,
                    "previousEmployeeId": null,
                    "newEmployeeId": 25,
                    "startAt": "2026-11-30T08:00:00",
                    "endAt": "2026-11-30T17:00:00",
                    "occurredAt": "2026-11-29T14:30:00"
                }
                """;

        ShiftEventDTO dto = objectMapper.readValue(
                json,
                ShiftEventDTO.class
        );

        assertNotNull(dto);
        assertEquals(ShiftEventType.SHIFT_CANCELLED, dto.getEventType());
        assertEquals(10L, dto.getShiftId());
        assertNull(dto.getPreviousEmployeeId());
        assertEquals(25L, dto.getNewEmployeeId());

        assertEquals(
                LocalDateTime.parse("2026-11-30T08:00:00"),
                dto.getStartAt()
        );

        assertEquals(
                LocalDateTime.parse("2026-11-30T17:00:00"),
                dto.getEndAt()
        );

        assertEquals(
                LocalDateTime.parse("2026-11-29T14:30:00"),
                dto.getOccurredAt()
        );
    }

    @Test
    void shouldSerializeShiftEventDTOToJson() throws Exception {


        ShiftEventDTO dto = new ShiftEventDTO(
                ShiftEventType.SHIFT_CREATED,
                10L,
                null,
                25L,
                LocalDateTime.parse("2026-11-30T08:00:00"),
                LocalDateTime.parse("2026-11-30T17:00:00"),
                LocalDateTime.parse("2026-11-29T14:30:00")
        );


        String json = objectMapper.writeValueAsString(dto);

        assertNotNull(json);

        assertTrue(json.contains("\"eventType\":\"SHIFT_CREATED\""));
        assertTrue(json.contains("\"shiftId\":10"));
        assertTrue(json.contains("\"previousEmployeeId\":null"));
        assertTrue(json.contains("\"newEmployeeId\":25"));
        assertTrue(json.contains("\"startAt\":\"2026-11-30T08:00:00\""));
        assertTrue(json.contains("\"endAt\":\"2026-11-30T17:00:00\""));
        assertTrue(json.contains("\"occurredAt\":\"2026-11-29T14:30:00\""));
    }
}
