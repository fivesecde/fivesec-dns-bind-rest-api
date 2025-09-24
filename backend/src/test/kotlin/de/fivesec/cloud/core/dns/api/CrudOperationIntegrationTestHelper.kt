package de.fivesec.cloud.core.dns.api

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.MvcResult
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import java.util.*

class CrudOperationIntegrationTestHelper(
    private val objectMapper: ObjectMapper,
    private val mockMvc: MockMvc,
    private val apiKey: String?
) {

    fun <T> createRecord(payload: T, expectedStatus: Int): MvcResult {
        return mockMvc.perform(
            MockMvcRequestBuilders.post("/api/v1/dns")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(payload))
                .header("X-API-KEY", apiKey)

        )
            .andExpect(MockMvcResultMatchers.status().`is`(expectedStatus))
            .andReturn()
    }

    fun <T> updateRecord(id: UUID, payload: T, expectedStatus: Int): MvcResult {
        return mockMvc.perform(
            MockMvcRequestBuilders.put("/api/v1/dns/$id")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(payload))
                .header("X-API-KEY", apiKey)
        )
            .andExpect(MockMvcResultMatchers.status().`is`(expectedStatus))
            .andReturn()
    }

    fun verifyRecord(id: UUID, expectedStatus: Int): MvcResult {
        return mockMvc.perform(
            MockMvcRequestBuilders.get("/api/v1/dns/$id")
                .header("X-API-KEY", apiKey)
        )
            .andExpect(MockMvcResultMatchers.status().`is`(expectedStatus))
            .andReturn()
    }

    fun deleteRecord(id: UUID, expectedStatus: Int): MvcResult {
        return mockMvc.perform(
            MockMvcRequestBuilders.delete("/api/v1/dns/$id")
                .header("X-API-KEY", apiKey)
        )
            .andExpect(MockMvcResultMatchers.status().`is`(expectedStatus))
            .andReturn()
    }
}