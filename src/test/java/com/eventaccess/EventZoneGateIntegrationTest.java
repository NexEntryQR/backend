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
class EventZoneGateIntegrationTest extends AbstractMysqlIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createsEventZoneGateAndReadsOccupancy() throws Exception {
        MvcResult eventResult = mockMvc.perform(post("/api/events")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "name": "Summer Access",
                      "venue": "Main Arena",
                      "description": "Phase 2 smoke event",
                      "startDatetime": "2030-08-01T10:00:00",
                      "endDatetime": "2030-08-01T22:00:00"
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").isNumber())
            .andExpect(jsonPath("$.status").value("DRAFT"))
            .andReturn();

        long eventId = JsonPathSupport.longValue(eventResult, "$.id");

        MvcResult zoneResult = mockMvc.perform(post("/api/events/{eventId}/zones", eventId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "name": "VIP West",
                      "type": "VIP",
                      "regular": false,
                      "capacity": 250
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.eventId").value(eventId))
            .andExpect(jsonPath("$.occupied").value(0))
            .andExpect(jsonPath("$.available").value(250))
            .andReturn();

        long zoneId = JsonPathSupport.longValue(zoneResult, "$.id");

        mockMvc.perform(post("/api/zones/{zoneId}/gates", zoneId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "name": "VIP Gate A",
                      "directionMode": "BOTH"
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.zoneId").value(zoneId))
            .andExpect(jsonPath("$.active").value(true));

        mockMvc.perform(get("/api/zones/{zoneId}/occupancy", zoneId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.capacity").value(250))
            .andExpect(jsonPath("$.occupied").value(0))
            .andExpect(jsonPath("$.available").value(250));

        mockMvc.perform(get("/api/events/{eventId}/gates", eventId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].name").value("VIP Gate A"));
    }
}
