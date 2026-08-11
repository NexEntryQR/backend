package com.eventaccess;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.eventaccess.support.AbstractMysqlIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class AttendanceScanIntegrationTest extends AbstractMysqlIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void scanningZoneCodeMarksAttendanceAndIncrementsOccupancy() throws Exception {
        MvcResult eventResult = mockMvc.perform(post("/api/events")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "name": "Scan Flow Event",
                      "venue": "Main Arena",
                      "startDatetime": "2030-09-01T10:00:00",
                      "endDatetime": "2030-09-01T22:00:00"
                    }
                    """))
            .andExpect(status().isCreated())
            .andReturn();
        long eventId = JsonPathSupport.longValue(eventResult, "$.id");

        MvcResult zoneResult = mockMvc.perform(post("/api/events/{eventId}/zones", eventId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "name": "General Admission",
                      "type": "REGULAR",
                      "regular": true,
                      "capacity": 2
                    }
                    """))
            .andExpect(status().isCreated())
            .andReturn();
        long zoneId = JsonPathSupport.longValue(zoneResult, "$.id");

        MvcResult gateResult = mockMvc.perform(post("/api/zones/{zoneId}/gates", zoneId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "name": "Main Gate",
                      "directionMode": "IN"
                    }
                    """))
            .andExpect(status().isCreated())
            .andReturn();
        long gateId = JsonPathSupport.longValue(gateResult, "$.id");

        mockMvc.perform(post("/api/gates/{gateId}/scan", gateId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\": 100}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.zoneId").value(zoneId))
            .andExpect(jsonPath("$.gateId").value(gateId))
            .andExpect(jsonPath("$.occupied").value(1));

        mockMvc.perform(get("/api/zones/{zoneId}/occupancy", zoneId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.occupied").value(1))
            .andExpect(jsonPath("$.available").value(1));

        mockMvc.perform(post("/api/gates/{gateId}/scan", gateId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\": 100}"))
            .andExpect(status().isConflict());

        mockMvc.perform(post("/api/gates/{gateId}/scan", gateId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\": 999}"))
            .andExpect(status().isNotFound());
    }

    @Test
    void vipAttendeeMustPassThroughRegularZoneBeforeAndAfterTheirOwnZone() throws Exception {
        MvcResult eventResult = mockMvc.perform(post("/api/events")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "name": "Hierarchy Flow Event",
                      "venue": "Main Arena",
                      "startDatetime": "2030-09-01T10:00:00",
                      "endDatetime": "2030-09-01T22:00:00"
                    }
                    """))
            .andExpect(status().isCreated())
            .andReturn();
        long eventId = JsonPathSupport.longValue(eventResult, "$.id");

        MvcResult regularZoneResult = mockMvc.perform(post("/api/events/{eventId}/zones", eventId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "name": "General Admission",
                      "type": "REGULAR",
                      "regular": true,
                      "capacity": 5
                    }
                    """))
            .andExpect(status().isCreated())
            .andReturn();
        long regularZoneId = JsonPathSupport.longValue(regularZoneResult, "$.id");

        MvcResult regularInGateResult = mockMvc.perform(post("/api/zones/{zoneId}/gates", regularZoneId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"Main In\", \"directionMode\": \"IN\"}"))
            .andExpect(status().isCreated())
            .andReturn();
        long regularInGateId = JsonPathSupport.longValue(regularInGateResult, "$.id");

        MvcResult regularOutGateResult = mockMvc.perform(post("/api/zones/{zoneId}/gates", regularZoneId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"Main Out\", \"directionMode\": \"OUT\"}"))
            .andExpect(status().isCreated())
            .andReturn();
        long regularOutGateId = JsonPathSupport.longValue(regularOutGateResult, "$.id");

        MvcResult vipZoneResult = mockMvc.perform(post("/api/events/{eventId}/zones", eventId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "name": "VIP Lounge",
                      "type": "VIP",
                      "regular": false,
                      "capacity": 5
                    }
                    """))
            .andExpect(status().isCreated())
            .andReturn();
        long vipZoneId = JsonPathSupport.longValue(vipZoneResult, "$.id");

        MvcResult vipGateResult = mockMvc.perform(post("/api/zones/{zoneId}/gates", vipZoneId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"VIP Gate\", \"directionMode\": \"BOTH\"}"))
            .andExpect(status().isCreated())
            .andReturn();
        long vipGateId = JsonPathSupport.longValue(vipGateResult, "$.id");

        // Regular zone codes are 100-104, so the VIP zone's codes continue from 105.
        int vipCode = 105;

        // A VIP-coded attendee must enter the regular zone first.
        mockMvc.perform(post("/api/gates/{gateId}/scan", regularInGateId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\": " + vipCode + "}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.zoneId").value(regularZoneId))
            .andExpect(jsonPath("$.direction").value("IN"));

        // Then into the VIP zone (BOTH gate auto-resolves to IN).
        mockMvc.perform(post("/api/gates/{gateId}/scan", vipGateId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\": " + vipCode + "}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.zoneId").value(vipZoneId))
            .andExpect(jsonPath("$.direction").value("IN"));

        // Can't leave the regular zone while still inside the VIP zone.
        mockMvc.perform(post("/api/gates/{gateId}/scan", regularOutGateId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\": " + vipCode + "}"))
            .andExpect(status().isBadRequest());

        // Leave the VIP zone (BOTH gate auto-resolves to OUT); free to re-enter VIP again.
        mockMvc.perform(post("/api/gates/{gateId}/scan", vipGateId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\": " + vipCode + "}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.direction").value("OUT"));

        mockMvc.perform(post("/api/gates/{gateId}/scan", vipGateId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\": " + vipCode + "}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.direction").value("IN"));

        mockMvc.perform(post("/api/gates/{gateId}/scan", vipGateId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\": " + vipCode + "}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.direction").value("OUT"));

        // Now back at regular-zone-only level: can exit the venue entirely.
        mockMvc.perform(post("/api/gates/{gateId}/scan", regularOutGateId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\": " + vipCode + "}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.direction").value("OUT"));

        // Having left entirely, jumping straight to the VIP gate is rejected until re-entering regular.
        mockMvc.perform(post("/api/gates/{gateId}/scan", vipGateId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\": " + vipCode + "}"))
            .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/gates/{gateId}/scan", regularInGateId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\": " + vipCode + "}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.direction").value("IN"));
    }

    @Test
    void plainRegularAttendeeCanCycleInAndOutWithoutAnySubZone() throws Exception {
        MvcResult eventResult = mockMvc.perform(post("/api/events")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "name": "Regular Cycle Event",
                      "venue": "Main Arena",
                      "startDatetime": "2030-09-01T10:00:00",
                      "endDatetime": "2030-09-01T22:00:00"
                    }
                    """))
            .andExpect(status().isCreated())
            .andReturn();
        long eventId = JsonPathSupport.longValue(eventResult, "$.id");

        MvcResult zoneResult = mockMvc.perform(post("/api/events/{eventId}/zones", eventId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "name": "General Admission",
                      "type": "REGULAR",
                      "regular": true,
                      "capacity": 2
                    }
                    """))
            .andExpect(status().isCreated())
            .andReturn();
        long zoneId = JsonPathSupport.longValue(zoneResult, "$.id");

        MvcResult gateResult = mockMvc.perform(post("/api/zones/{zoneId}/gates", zoneId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"Main Gate\", \"directionMode\": \"BOTH\"}"))
            .andExpect(status().isCreated())
            .andReturn();
        long gateId = JsonPathSupport.longValue(gateResult, "$.id");

        mockMvc.perform(post("/api/gates/{gateId}/scan", gateId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\": 100}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.direction").value("IN"))
            .andExpect(jsonPath("$.occupied").value(1));

        mockMvc.perform(post("/api/gates/{gateId}/scan", gateId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\": 100}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.direction").value("OUT"))
            .andExpect(jsonPath("$.occupied").value(0));

        mockMvc.perform(post("/api/gates/{gateId}/scan", gateId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\": 100}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.direction").value("IN"))
            .andExpect(jsonPath("$.occupied").value(1));
    }
}
